package com.example.sanraksha.front

import android.util.Log
import com.example.sanraksha.AssociateUuidRequestDto
import com.example.sanraksha.RegisterPatientRequestDto
import com.example.sanraksha.healthApiService
import com.example.sanraksha.retrofitInstance
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class PatientRepository(
    private val patientDao: PatientDao,
    private val api: healthApiService = retrofitInstance.api
) {

    // Thread-safe per-patient mutex registry keyed by clientPatientUuid.
    // Retaining mutexes for the repository's lifecycle is acceptable and appropriate
    // because each frontline ASHA worker manages a finite catchment population (typically 50-500 patients).
    // Each Mutex instance consumes < 50 bytes of heap (< 25 KB total), ensuring bounded memory
    // while eliminating the risk of evicting a Mutex that another queued coroutine is waiting for.
    private val patientMutexes = ConcurrentHashMap<String, Mutex>()

    private fun getMutexForPatient(clientPatientUuid: String): Mutex {
        return patientMutexes.computeIfAbsent(clientPatientUuid) { Mutex() }
    }

    suspend fun addAPatient(patient: Patient): Long {
        return patientDao.addAPatient(patient)
    }

    fun getPatients(): Flow<List<Patient>> = patientDao.getAllPatient()

    fun getPatientById(id: Long): Flow<Patient> {
        return patientDao.getPatientById(id)
    }

    suspend fun getPatientByIdDirect(id: Long): Patient? {
        return patientDao.getPatientByIdDirect(id)
    }

    suspend fun getPatientByUuid(uuid: String): Patient? {
        return patientDao.getPatientByUuid(uuid)
    }

    suspend fun updatePatient(patient: Patient) {
        patientDao.updatePatient(patient)
    }

    suspend fun deletePatient(patient: Patient) {
        patientDao.deletePatient(patient)
    }

    suspend fun updateBackendPatientId(id: Long, backendId: Long) {
        patientDao.updateBackendPatientId(id, backendId)
    }

    fun getUnregisteredPatients(): Flow<List<Patient>> {
        return patientDao.getUnregisteredPatients()
    }

    /**
     * Resolves backendPatientId for a given localPatientId with per-patient concurrency synchronization.
     *
     * Concurrency Guarantee & Legacy Patient Safety:
     * 1. Initial fast-path check: returns cached backend ID immediately without lock overhead if already present.
     * 2. Legacy Patient Guard: If the patient is a migrated legacy patient (isLegacy == true), automatic cloud
     *    registration is BLOCKED to prevent duplicate backend patient creation and clinical history splitting.
     *    Returns null until explicitly reconciled via reconcileLegacyPatient().
     * 3. Per-patient Mutex: acquired using clientPatientUuid. Calls for different patients run concurrently.
     * 4. Double-Checked Database Read: re-reads patient from Room after lock acquisition to check if another
     *    concurrent coroutine already registered or reconciled the patient while this caller was waiting.
     * 5. Idempotent Cloud Registration: calls backend API only if patient is a genuinely new patient (isLegacy == false).
     * 6. Atomicity: backend ID is saved to Room before returning; if Room persistence fails, returns null.
     * 7. Structured Concurrency: CancellationException is rethrown to respect coroutine cancellation.
     * 8. Guaranteed Lock Release: Mutex.withLock guarantees unlock even on exceptions or cancellation.
     */
    suspend fun getOrRegisterBackendPatient(localPatientId: Long): Long? {
        // Step 1: Initial read from Room
        val initialPatient = patientDao.getPatientByIdDirect(localPatientId) ?: return null

        // Step 2: Fast-path return if already registered or reconciled
        if (initialPatient.backendPatientId != null && initialPatient.backendPatientId > 0L) {
            return initialPatient.backendPatientId
        }

        // Step 3: Safety Guard - Legacy patients must NOT be automatically registered as new backend patients.
        // They must remain unresolved until explicit reconciliation identifies the correct existing backend record.
        if (initialPatient.isLegacy) {
            Log.w("PatientRepository", "Patient localId=$localPatientId is a legacy patient requiring explicit reconciliation. Automatic cloud registration blocked.")
            return null
        }

        // Step 4: Obtain per-patient mutex using stable clientPatientUuid
        val mutex = getMutexForPatient(initialPatient.clientPatientUuid)

        // Step 5: Acquire lock (withLock guarantees release on normal exit, exception, or cancellation)
        return mutex.withLock {
            // Step 6: MANDATORY Double-Checked Read from Room after acquiring lock
            val patient = patientDao.getPatientByIdDirect(localPatientId) ?: return@withLock null
            if (patient.backendPatientId != null && patient.backendPatientId > 0L) {
                return@withLock patient.backendPatientId
            }

            // Secondary check: verify legacy flag inside critical section
            if (patient.isLegacy) {
                Log.w("PatientRepository", "Patient localId=$localPatientId is a legacy patient. Registration blocked inside lock.")
                return@withLock null
            }

            // Step 7: Genuinely new patient - Backend cloud registration
            try {
                val req = RegisterPatientRequestDto(
                    clientPatientUuid = patient.clientPatientUuid,
                    name = patient.name.ifBlank { null },
                    state = patient.state.ifBlank { null }
                )
                val response = api.registerPatient(req)
                if (response.isSuccessful && response.body() != null) {
                    val backendId = response.body()!!.patientId
                    if (backendId > 0L) {
                        // Step 8: Persist returned backend ID to Room
                        try {
                            patientDao.updateBackendPatientId(localPatientId, backendId)
                            backendId
                        } catch (persistEx: Exception) {
                            if (persistEx is CancellationException) throw persistEx
                            Log.e("PatientRepository", "Failed to persist backend ID to Room: ${persistEx.message}", persistEx)
                            null
                        }
                    } else {
                        Log.w("PatientRepository", "Invalid backend patient ID received: $backendId")
                        null
                    }
                } else {
                    Log.w("PatientRepository", "Backend registration failed: HTTP ${response.code()} ${response.message()}")
                    null
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("PatientRepository", "Network/Registration error: ${e.message}", e)
                null
            }
        }
    }

    /**
     * Explicitly associates a legacy local patient with an existing verified backend patient ID.
     * Calls backend POST /mental-health/patients/{patient_id}/associate-uuid with the patient's clientPatientUuid.
     * On successful association, updates backend_patient_id and clears is_legacy flag in Room.
     *
     * @param localPatientId The local Room patient ID.
     * @param backendPatientId The verified backend patient ID to associate with.
     * @return true if association succeeded and was persisted in Room; false otherwise.
     */
    suspend fun reconcileLegacyPatient(localPatientId: Long, backendPatientId: Long): Boolean {
        val initialPatient = patientDao.getPatientByIdDirect(localPatientId) ?: return false

        // If already associated with this exact backend ID and no longer legacy, return true immediately
        if (initialPatient.backendPatientId != null && initialPatient.backendPatientId == backendPatientId && !initialPatient.isLegacy) {
            return true
        }

        val mutex = getMutexForPatient(initialPatient.clientPatientUuid)
        return mutex.withLock {
            val patient = patientDao.getPatientByIdDirect(localPatientId) ?: return@withLock false
            if (patient.backendPatientId != null && patient.backendPatientId == backendPatientId && !patient.isLegacy) {
                return@withLock true
            }

            try {
                val req = AssociateUuidRequestDto(clientPatientUuid = patient.clientPatientUuid)
                val response = api.associatePatientUuid(backendPatientId, req)
                if (response.isSuccessful && response.body() != null) {
                    try {
                        patientDao.reconcileLegacyPatient(localPatientId, backendPatientId)
                        Log.i("PatientRepository", "Legacy patient localId=$localPatientId successfully reconciled with backendId=$backendPatientId")
                        true
                    } catch (persistEx: Exception) {
                        if (persistEx is CancellationException) throw persistEx
                        Log.e("PatientRepository", "Failed to persist reconciliation to Room: ${persistEx.message}", persistEx)
                        false
                    }
                } else {
                    Log.w("PatientRepository", "Legacy reconciliation failed: HTTP ${response.code()} ${response.message()}")
                    false
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("PatientRepository", "Legacy reconciliation error: ${e.message}", e)
                false
            }
        }
    }
}