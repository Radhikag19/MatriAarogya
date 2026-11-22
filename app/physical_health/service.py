"""
service.py — Business logic for Canonical Physical Health Assessments and SHAP Explainability.
"""
from typing import Dict, Any, Tuple, Optional, List
from pathlib import Path
import logging

from app.mental_health import store
from app.explainability.shap_service import explain_physical_vitals_prediction
from .schemas import CreatePhysicalAssessmentRequest, PhysicalAssessmentResponse, GenerateExplanationResponse

logger = logging.getLogger("sanraksha.physical_health")


def ingest_physical_assessment(
    req: CreatePhysicalAssessmentRequest,
    db_path: Optional[Path] = None
) -> Tuple[Dict[str, Any], bool]:
    """
    Ingests a physical assessment idempotently into the physical_assessment table.
    Preserves original TFLite prediction and probability without re-inference.
    Returns (assessment_dict, is_duplicate).
    """
    vitals = req.resolve_vitals()

    data = {
        "client_assessment_uuid": req.client_assessment_uuid,
        "patient_id": req.patient_id,
        "visit_id": req.visit_id,
        "age": vitals.age,
        "systolic_bp": vitals.systolic_bp,
        "diastolic_bp": vitals.diastolic_bp,
        "blood_sugar": vitals.blood_sugar,
        "body_temp": vitals.body_temp,
        "bmi": vitals.bmi,
        "heart_rate": vitals.heart_rate,
        "previous_complications": vitals.previous_complications,
        "preexisting_diabetes": vitals.preexisting_diabetes,
        "gestational_diabetes": vitals.gestational_diabetes,
        "mental_health": vitals.mental_health,
        "predicted_risk": req.predicted_risk,
        "risk_probability": req.risk_probability,
        "prediction_label": req.prediction_label or ("High Risk" if req.predicted_risk == 1 else "Low Risk"),
        "prediction_source": req.prediction_source,
        "model_name": req.model_name or "Improved Keras Maternal Risk Classifier",
        "model_version": req.model_version or "v2_10feature_ann",
        "assessment_timestamp": req.assessment_timestamp,
        "sync_status": "SYNCED",
        "explanation_status": "NOT_REQUESTED",
    }

    if db_path is not None:
        assessment, is_duplicate = store.save_physical_assessment(data, db_path=db_path)
    else:
        assessment, is_duplicate = store.save_physical_assessment(data)

    assessment["blood_sugar_unit"] = "mg/dL"
    assessment["is_duplicate"] = is_duplicate
    return assessment, is_duplicate


def get_physical_assessment(
    assessment_id: str,
    db_path: Optional[Path] = None
) -> Optional[Dict[str, Any]]:
    """Retrieves saved physical assessment by its primary key ID."""
    if db_path is not None:
        assessment = store.get_physical_assessment(assessment_id, db_path=db_path)
    else:
        assessment = store.get_physical_assessment(assessment_id)

    if assessment:
        assessment["blood_sugar_unit"] = "mg/dL"
        assessment["is_duplicate"] = False
    return assessment


def get_patient_physical_assessments(
    patient_id: int,
    db_path: Optional[Path] = None
) -> List[Dict[str, Any]]:
    """Retrieves all physical assessments for a patient in reverse-chronological order, with attached explanation if completed."""
    if db_path is not None:
        patient = store.get_patient(patient_id, db_path=db_path)
    else:
        patient = store.get_patient(patient_id)
    if not patient:
        raise ValueError(f"Patient with ID {patient_id} does not exist.")

    if db_path is not None:
        assessments = store.get_patient_physical_assessments(patient_id, db_path=db_path)
    else:
        assessments = store.get_patient_physical_assessments(patient_id)

    results = []
    for pa in assessments:
        pa["blood_sugar_unit"] = "mg/dL"
        pa["is_duplicate"] = False
        expl = None
        if pa.get("explanation_status") == "COMPLETED":
            if db_path is not None:
                expl = store.get_assessment_prediction_explanation(pa["assessment_id"], db_path=db_path)
            else:
                expl = store.get_assessment_prediction_explanation(pa["assessment_id"])
        pa["explanation"] = expl
        results.append(pa)
    return results


def generate_and_persist_explanation(
    assessment_id: str,
    db_path: Optional[Path] = None
) -> Dict[str, Any]:
    """
    Generates SHAP explanation using Keras KernelExplainer, validates additivity
    against the stored TFLite probability, and persists to prediction_explanation.
    Reconciliation check: delta = abs(stored_probability - (base_value + sum(shap_values))) <= 0.05.
    Retries with nsamples=100 if initial check fails.
    Never overwrites the stored assessment prediction or probability.
    """
    assessment = get_physical_assessment(assessment_id, db_path=db_path)
    if not assessment:
        raise ValueError(f"Physical assessment {assessment_id} not found.")

    # Check if explanation already exists (completed previously)
    if db_path is not None:
        existing_expl = store.get_assessment_prediction_explanation(assessment_id, db_path=db_path)
    else:
        existing_expl = store.get_assessment_prediction_explanation(assessment_id)

    if existing_expl:
        return {
            "assessment_id": assessment_id,
            "patient_id": assessment["patient_id"],
            "status": "COMPLETED",
            "discrepancy": 0.0,
            "explanation": existing_expl,
            "message": "Existing persisted SHAP explanation returned without regeneration."
        }

    # Mark explanation status as PENDING during generation
    if db_path is not None:
        store.update_physical_assessment_explanation_status(assessment_id, "PENDING", db_path=db_path)
    else:
        store.update_physical_assessment_explanation_status(assessment_id, "PENDING")

    vitals_inputs = {
        "Age": assessment["age"],
        "Systolic_BP": assessment["systolic_bp"],
        "Diastolic": assessment["diastolic_bp"],
        "BS": assessment["blood_sugar"],  # in mg/dL!
        "BMI": assessment["bmi"],
        "Previous_Complications": assessment["previous_complications"],
        "Preexisting_Diabetes": assessment["preexisting_diabetes"],
        "Gestational_Diabetes": assessment["gestational_diabetes"],
        "Mental_Health": assessment["mental_health"],
        "Heart_Rate": assessment["heart_rate"],
    }

    stored_prob = float(assessment["risk_probability"])
    stored_pred = int(assessment["predicted_risk"])

    # Attempt 1: Standard sampling (nsamples=60)
    expl = explain_physical_vitals_prediction(vitals_inputs, stored_pred, stored_prob, nsamples=60)
    reconstructed_prob = expl.base_value + expl.contributions_sum
    delta = abs(stored_prob - reconstructed_prob)
    logger.info(f"Assessment {assessment_id} SHAP Attempt 1: delta={delta:.4f} (stored={stored_prob}, recon={reconstructed_prob:.4f})")

    # Retry if delta > 0.05
    if delta > 0.05:
        logger.warning(f"Assessment {assessment_id} SHAP discrepancy {delta:.4f} > 0.05, retrying with nsamples=100...")
        expl = explain_physical_vitals_prediction(vitals_inputs, stored_pred, stored_prob, nsamples=100)
        reconstructed_prob = expl.base_value + expl.contributions_sum
        delta = abs(stored_prob - reconstructed_prob)
        logger.info(f"Assessment {assessment_id} SHAP Attempt 2: delta={delta:.4f}")

    if delta <= 0.05:
        # Success: Persist explanation linked by assessment_id
        expl_payload = {
            "patient_id": assessment["patient_id"],
            "visit_id": assessment.get("visit_id"),
            "model_name": expl.model_name,
            "model_version": expl.model_version,
            "prediction_class": expl.prediction_class,
            "prediction_score": stored_prob,  # Maintain stored probability exactly
            "base_value": expl.base_value,
            "shap_values": {c.feature_name: c.shap_value for c in expl.feature_contributions},
            "top_features": expl.top_risk_drivers,
            "limitations_disclaimer": expl.disclaimer,
        }
        if db_path is not None:
            store.save_assessment_prediction_explanation(assessment_id, expl_payload, db_path=db_path)
        else:
            store.save_assessment_prediction_explanation(assessment_id, expl_payload)

        return {
            "assessment_id": assessment_id,
            "patient_id": assessment["patient_id"],
            "status": "COMPLETED",
            "discrepancy": round(delta, 4),
            "explanation": expl.model_dump() if hasattr(expl, "model_dump") else expl.dict(),
            "message": "SHAP explanation generated, validated, and persisted successfully."
        }
    else:
        # Failed after retry: mark status as FAILED and record diagnostic details
        if db_path is not None:
            store.update_physical_assessment_explanation_status(assessment_id, "FAILED", db_path=db_path)
        else:
            store.update_physical_assessment_explanation_status(assessment_id, "FAILED")

        logger.error(f"Assessment {assessment_id} SHAP failed additivity validation after retry: delta={delta:.4f}")
        return {
            "assessment_id": assessment_id,
            "patient_id": assessment["patient_id"],
            "status": "FAILED",
            "discrepancy": round(delta, 4),
            "explanation": None,
            "message": f"SHAP explanation additivity discrepancy ({delta:.4f}) exceeded tolerance (0.05) after retry.",
            "error_details": f"Stored probability: {stored_prob}, Reconstructed sum: {reconstructed_prob:.4f}"
        }


def get_assessment_explanation(
    assessment_id: str,
    db_path: Optional[Path] = None
) -> Tuple[Optional[Dict[str, Any]], str]:
    """
    Retrieves the persisted SHAP explanation for an assessment.
    Returns (explanation_dict, explanation_status).
    """
    assessment = get_physical_assessment(assessment_id, db_path=db_path)
    if not assessment:
        raise ValueError(f"Physical assessment {assessment_id} not found.")

    status = assessment.get("explanation_status", "NOT_REQUESTED")

    if db_path is not None:
        expl = store.get_assessment_prediction_explanation(assessment_id, db_path=db_path)
    else:
        expl = store.get_assessment_prediction_explanation(assessment_id)

    return expl, status
