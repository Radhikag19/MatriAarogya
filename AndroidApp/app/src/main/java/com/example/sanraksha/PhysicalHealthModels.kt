package com.example.sanraksha

import com.google.gson.annotations.SerializedName

// ── Physical Health Data Transfer Objects (Canonical API) ────────────────────

data class CreatePhysicalAssessmentDto(
    @SerializedName("client_assessment_uuid") val clientAssessmentUuid: String,
    @SerializedName("patient_id") val patientId: Long,
    @SerializedName("visit_id") val visitId: Long? = null,
    @SerializedName("age") val age: Int,
    @SerializedName("systolic_bp") val systolicBp: Float,
    @SerializedName("diastolic_bp") val diastolicBp: Float,
    @SerializedName("blood_sugar") val bloodSugar: Float,
    @SerializedName("body_temp") val bodyTemp: Float? = null,
    @SerializedName("bmi") val bmi: Float,
    @SerializedName("heart_rate") val heartRate: Float,
    @SerializedName("previous_complications") val previousComplications: Int = 0,
    @SerializedName("preexisting_diabetes") val preexistingDiabetes: Int = 0,
    @SerializedName("gestational_diabetes") val gestationalDiabetes: Int = 0,
    @SerializedName("mental_health") val mentalHealth: Int = 0,
    @SerializedName("predicted_risk") val predictedRisk: Int,
    @SerializedName("risk_probability") val riskProbability: Float,
    @SerializedName("prediction_label") val predictionLabel: String? = null,
    @SerializedName("prediction_source") val predictionSource: String = "android_offline_tflite",
    @SerializedName("model_name") val model_name: String = "Improved Keras Maternal Risk Classifier",
    @SerializedName("model_version") val model_version: String = "v2_10feature_ann",
    @SerializedName("assessment_timestamp") val assessmentTimestamp: String
)

data class PhysicalAssessmentResponseDto(
    @SerializedName("assessment_id") val assessmentId: String,
    @SerializedName("client_assessment_uuid") val clientAssessmentUuid: String,
    @SerializedName("patient_id") val patientId: Long,
    @SerializedName("visit_id") val visitId: Long? = null,
    @SerializedName("age") val age: Int? = null,
    @SerializedName("systolic_bp") val systolicBp: Float? = null,
    @SerializedName("diastolic_bp") val diastolicBp: Float? = null,
    @SerializedName("blood_sugar") val bloodSugar: Float? = null,
    @SerializedName("blood_sugar_unit") val bloodSugarUnit: String = "mg/dL",
    @SerializedName("body_temp") val bodyTemp: Float? = null,
    @SerializedName("bmi") val bmi: Float? = null,
    @SerializedName("heart_rate") val heartRate: Float? = null,
    @SerializedName("predicted_risk") val predictedRisk: Int,
    @SerializedName("risk_probability") val riskProbability: Float,
    @SerializedName("prediction_label") val predictionLabel: String,
    @SerializedName("prediction_source") val predictionSource: String,
    @SerializedName("sync_status") val syncStatus: String = "SYNCED",
    @SerializedName("explanation_status") val explanationStatus: String = "NOT_REQUESTED",
    @SerializedName("is_duplicate") val isDuplicate: Boolean = false,
    @SerializedName("assessment_timestamp") val assessmentTimestamp: String,
    @SerializedName("synced_at") val syncedAt: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("explanation") val explanation: PhysicalShapExplanationDto? = null
)

data class GenerateExplanationResponseDto(
    @SerializedName("assessment_id") val assessmentId: String,
    @SerializedName("patient_id") val patientId: Long,
    @SerializedName("status") val status: String,
    @SerializedName("discrepancy") val discrepancy: Float? = null,
    @SerializedName("explanation") val explanation: PhysicalShapExplanationDto? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("error_details") val errorDetails: String? = null
)

data class PhysicalShapExplanationDto(
    @SerializedName("base_value") val baseValue: Float? = null,
    @SerializedName("contributions_sum") val contributionsSum: Float? = null,
    @SerializedName("top_risk_drivers") val topRiskDrivers: List<String> = emptyList(),
    @SerializedName("human_guidance") val humanGuidance: List<String> = emptyList(),
    @SerializedName("shap_values") val shapValues: Map<String, Float> = emptyMap(),
    @SerializedName("model_name") val modelName: String? = null,
    @SerializedName("prediction_score") val predictionScore: Float? = null
)
