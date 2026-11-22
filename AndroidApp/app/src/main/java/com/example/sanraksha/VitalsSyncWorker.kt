package com.example.sanraksha

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.sanraksha.front.Graph
import com.example.sanraksha.front.PatientRepository
import com.example.sanraksha.front.VitalsRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException

/**
 * Dedicated WorkManager worker for synchronizing offline and pending physical health assessments.
 *
 * Requirements:
 * 1. Synchronizes strictly physical health records (table `vitals`).
 * 2. Selects only records with sync_status = 'PENDING'.
 * 3. Never uploads LEGACY_LOCAL or SYNCED records.
 * 4. Resolves backend patient ID using patientRepository. Never sends local Room patient ID.
 * 5. Calls canonical endpoint POST /physical-health/assessments.
 * 6. Updates Room to SYNCED with timestamp on 201 Created or 200 OK duplicate.
 * 7. On network or server error, retains PENDING and retries with backoff.
 * 8. On unrecoverable error, marks FAILED without deleting the record.
 */
class VitalsSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    private val vitalsRepository: VitalsRepository by lazy {
        try {
            Graph.vitalsRepository
        } catch (e: Exception) {
            Graph.provide(applicationContext)
            Graph.vitalsRepository
        }
    }

    private val patientRepository: PatientRepository by lazy {
        try {
            Graph.patientRepository
        } catch (e: Exception) {
            Graph.provide(applicationContext)
            Graph.patientRepository
        }
    }

    private val api: healthApiService by lazy {
        retrofitInstance.api
    }

    override suspend fun doWork(): Result {
        Log.i(TAG, "Starting physical health assessments synchronization...")
        val pendingList = try {
            vitalsRepository.getPendingVitals()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to query pending vitals from Room: ${e.message}", e)
            return Result.retry()
        }

        var hasTransientErrors = false

        val isoFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

        if (pendingList.isNotEmpty()) {
            Log.i(TAG, "Found ${pendingList.size} pending physical assessments to sync.")
        } else {
            Log.i(TAG, "No pending physical assessments in Room. Checking previously synced assessments for deferred SHAP retry.")
        }

        for (vital in pendingList) {
            try {
                // Step 1: Resolve backend patient ID
                var backendPatientId = vital.backendPatientId
                if (backendPatientId == null || backendPatientId <= 0L) {
                    backendPatientId = patientRepository.getOrRegisterBackendPatient(vital.patientId)
                }

                if (backendPatientId == null || backendPatientId <= 0L) {
                    Log.w(TAG, "Cannot resolve backend patient ID for local patient ID ${vital.patientId}. Keeping assessment ${vital.assessmentUuid} PENDING.")
                    hasTransientErrors = true
                    continue
                }

                // Step 2: Format ISO timestamp from assessment date or current time
                val nowIso = isoFormatter.format(Date())
                val assessmentTimestamp = if (vital.date.isNotBlank()) {
                    try {
                        val parsedDate = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).parse(vital.date)
                        if (parsedDate != null) isoFormatter.format(parsedDate) else nowIso
                    } catch (e: Exception) {
                        nowIso
                    }
                } else {
                    nowIso
                }

                // Step 3: Map to canonical DTO
                val riskProb = vital.riskProbability
                if (riskProb == null) {
                    Log.e(TAG, "Assessment ${vital.assessmentUuid} has null riskProbability. Cannot sync without model probability; marking FAILED.")
                    vitalsRepository.updateSyncStatus(
                        uuid = vital.assessmentUuid,
                        status = "FAILED",
                        syncedAt = null,
                        backendPatientId = backendPatientId
                    )
                    continue
                }

                val dto = CreatePhysicalAssessmentDto(
                    clientAssessmentUuid = vital.assessmentUuid,
                    patientId = backendPatientId,
                    visitId = null,
                    age = vital.Age,
                    systolicBp = vital.Systolic_BP,
                    diastolicBp = vital.Diastolic,
                    bloodSugar = vital.BS, // Strictly in mg/dL
                    bodyTemp = if (vital.Body_Temp > 0f) vital.Body_Temp else null,
                    bmi = vital.BMI,
                    heartRate = vital.Heart_Rate,
                    previousComplications = vital.Previous_Complications,
                    preexistingDiabetes = vital.Preexisting_Diabetes,
                    gestationalDiabetes = vital.Gestational_Diabetes,
                    mentalHealth = vital.Mental_Health,
                    predictedRisk = vital.predictedRisk,
                    riskProbability = riskProb,
                    predictionLabel = vital.predictedRiskLabel.ifBlank { if (vital.predictedRisk == 1) "High Risk" else "Low Risk" },
                    predictionSource = "android_offline_tflite",
                    assessmentTimestamp = assessmentTimestamp
                )

                // Step 4: Submit to backend
                Log.d(TAG, "Uploading assessment ${dto.clientAssessmentUuid} for backend patient ${dto.patientId}...")
                val response = api.syncPhysicalAssessment(dto)

                if (response.isSuccessful && response.body() != null) {
                    val respBody = response.body()!!
                    val syncedAt = respBody.syncedAt ?: nowIso
                    vitalsRepository.updateSyncStatus(
                        uuid = vital.assessmentUuid,
                        status = "SYNCED",
                        syncedAt = syncedAt,
                        backendPatientId = backendPatientId
                    )
                    Log.i(TAG, "Assessment ${vital.assessmentUuid} successfully SYNCED (duplicate=${respBody.isDuplicate}).")

                    // Step 5: Trigger deferred SHAP explanation generation for offline-origin assessment
                    val serverAssessmentId = respBody.assessmentId
                    if (serverAssessmentId.isNotBlank() && dto.predictionSource == "android_offline_tflite") {
                        try {
                            Log.i(TAG, "Triggering deferred SHAP explanation for assessment $serverAssessmentId...")
                            val explResp = api.generateAssessmentExplanation(serverAssessmentId)
                            if (explResp.isSuccessful) {
                                val explBody = explResp.body()
                                Log.i(TAG, "Deferred SHAP explanation status for $serverAssessmentId: ${explBody?.status} (discrepancy=${explBody?.discrepancy})")
                            } else {
                                Log.w(TAG, "Deferred SHAP explanation returned HTTP ${explResp.code()} for $serverAssessmentId: ${explResp.errorBody()?.string()}")
                                if (explResp.code() >= 500 || explResp.code() == 408) {
                                    hasTransientErrors = true
                                }
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            // Isolated error: a failed explanation must never invalidate or delete the synced assessment
                            Log.w(TAG, "Non-fatal error triggering deferred SHAP explanation for $serverAssessmentId: ${e.message}")
                            hasTransientErrors = true
                        }
                    }
                } else {
                    val code = response.code()
                    val errorBody = response.errorBody()?.string() ?: ""
                    Log.e(TAG, "Assessment sync failed for ${vital.assessmentUuid}: HTTP $code - $errorBody")

                    if (code in 400..499 && code != 408 && code != 429) {
                        // Unrecoverable validation or patient association error
                        vitalsRepository.updateSyncStatus(
                            uuid = vital.assessmentUuid,
                            status = "FAILED",
                            syncedAt = null,
                            backendPatientId = backendPatientId
                        )
                        Log.e(TAG, "Assessment ${vital.assessmentUuid} marked FAILED due to unrecoverable client error.")
                    } else {
                        // 5xx server error, 408 timeout, or 429 rate limit
                        hasTransientErrors = true
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Network or processing exception syncing assessment ${vital.assessmentUuid}: ${e.message}", e)
                hasTransientErrors = true
            }
        }

        // Step 6: Durable retry for deferred SHAP explanations of previously synced offline assessments
        try {
            val syncedPatientIds = vitalsRepository.getSyncedBackendPatientIds()
            for (bPatientId in syncedPatientIds) {
                val historyResp = api.getPatientPhysicalAssessments(bPatientId)
                if (historyResp.isSuccessful && historyResp.body() != null) {
                    val assessments = historyResp.body()!!
                    for (pa in assessments) {
                        // Retry only offline assessments whose explanation was not requested (e.g. earlier network disconnect)
                        if (pa.predictionSource == "android_offline_tflite" && pa.explanationStatus == "NOT_REQUESTED") {
                            Log.i(TAG, "Retrying deferred SHAP explanation for previously synced assessment ${pa.assessmentId}...")
                            try {
                                val retryResp = api.generateAssessmentExplanation(pa.assessmentId)
                                if (!retryResp.isSuccessful && (retryResp.code() >= 500 || retryResp.code() == 408)) {
                                    hasTransientErrors = true
                                }
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                Log.w(TAG, "Transient error retrying SHAP for ${pa.assessmentId}: ${e.message}")
                                hasTransientErrors = true
                            }
                        }
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Non-fatal error checking pending deferred explanations: ${e.message}")
        }

        return if (hasTransientErrors) {
            Log.w(TAG, "Synchronization completed with transient errors. Scheduling retry.")
            Result.retry()
        } else {
            Log.i(TAG, "Synchronization completed successfully.")
            Result.success()
        }
    }

    companion object {
        const val TAG = "VitalsSyncWorker"
        const val WORK_NAME = "VitalsSyncWorker"
        const val PERIODIC_WORK_NAME = "VitalsSyncWorker_Periodic"

        /**
         * Builds the constraints required for synchronization: connected network.
         */
        fun buildConstraints(): Constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        /**
         * Builds the periodic work request (15-minute interval, connected network, exponential backoff).
         */
        fun buildPeriodicRequest(): PeriodicWorkRequest =
            PeriodicWorkRequestBuilder<VitalsSyncWorker>(15, TimeUnit.MINUTES)
                .setConstraints(buildConstraints())
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    30,
                    TimeUnit.SECONDS
                )
                .build()

        /**
         * Builds the immediate one-time work request (connected network, exponential backoff).
         */
        fun buildImmediateRequest(): OneTimeWorkRequest =
            OneTimeWorkRequestBuilder<VitalsSyncWorker>()
                .setConstraints(buildConstraints())
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    15,
                    TimeUnit.SECONDS
                )
                .build()

        /**
         * Enqueues periodic background synchronization (15-minute interval) with network constraints.
         * Uses ExistingPeriodicWorkPolicy.KEEP so subsequent application startups do not duplicate or reset the job.
         */
        fun enqueuePeriodic(context: Context) {
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                buildPeriodicRequest()
            )
            Log.d(TAG, "Enqueued periodic WorkManager sync task ($PERIODIC_WORK_NAME, 15 min interval).")
        }

        /**
         * Enqueues unique background synchronization with network connectivity constraints.
         */
        fun enqueue(context: Context) {
            WorkManager.getInstance(context).enqueueUniqueWork(
                WORK_NAME,
                ExistingWorkPolicy.KEEP,
                buildImmediateRequest()
            )
            Log.d(TAG, "Enqueued unique WorkManager sync task with network constraints.")
        }

        /**
         * Enqueues an immediate synchronization attempt (e.g. right after an assessment is saved).
         * Uses ExistingWorkPolicy.REPLACE so any running/pending immediate worker is replaced.
         */
        fun enqueueImmediate(context: Context) {
            WorkManager.getInstance(context).enqueueUniqueWork(
                "${WORK_NAME}_immediate",
                ExistingWorkPolicy.REPLACE,
                buildImmediateRequest()
            )
            Log.d(TAG, "Enqueued immediate WorkManager sync task.")
        }
    }
}
