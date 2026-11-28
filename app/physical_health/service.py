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


def evaluate_clinical_physical_risk(
    vitals: Dict[str, Any],
    raw_prob: Optional[float] = None
) -> Tuple[int, float, str]:
    """
    Evaluates maternal physical vitals against clinical safety guardrails (NHM/PMSMA obstetric guidelines).
    Returns (predicted_risk: 0 or 1, risk_probability: float, prediction_label: 'High Risk' | 'Low Risk').

    Clinical guardrails:
    1. Severe hypertension (Systolic >= 160 or Diastolic >= 110): Hypertensive crisis / severe preeclampsia -> prob >= 0.95
    2. Stage 1 / Gestational hypertension (Systolic >= 140 or Diastolic >= 90): High-Risk Pregnancy -> prob >= 0.75
    3. Severe hyperglycemia (Blood Sugar >= 200 mg/dL): Urgent diabetic complication -> prob >= 0.85
    4. Gestational diabetes / elevated sugar (Blood Sugar >= 140 mg/dL, or diabetes history) -> prob >= 0.70
    5. Obstetric complications history (Previous Complications > 0) -> prob >= 0.65
    6. Extreme tachycardia / bradycardia (Heart rate >= 120 or (0.0 < Heart rate <= 50.0)) -> prob >= 0.60
    """
    s = float(vitals.get("systolic_bp") if vitals.get("systolic_bp") is not None else (vitals.get("Systolic_BP") if vitals.get("Systolic_BP") is not None else 120.0))
    d = float(vitals.get("diastolic_bp") if vitals.get("diastolic_bp") is not None else (vitals.get("Diastolic") if vitals.get("Diastolic") is not None else 80.0))
    b_val = vitals.get("blood_sugar") if vitals.get("blood_sugar") is not None else vitals.get("BS")
    b = float(b_val) if b_val is not None else 100.0
    hr = float(vitals.get("heart_rate") if vitals.get("heart_rate") is not None else (vitals.get("Heart_Rate") if vitals.get("Heart_Rate") is not None else 75.0))
    prev_comp = int(vitals.get("previous_complications") or vitals.get("Previous_Complications") or 0)
    pre_diab = int(vitals.get("preexisting_diabetes") or vitals.get("Preexisting_Diabetes") or 0)
    gest_diab = int(vitals.get("gestational_diabetes") or vitals.get("Gestational_Diabetes") or 0)

    rule_prob = 0.0
    if s >= 160.0 or d >= 110.0:
        rule_prob = max(rule_prob, 0.95)
    elif s >= 140.0 or d >= 90.0:
        rule_prob = max(rule_prob, 0.75)

    if b >= 200.0:
        rule_prob = max(rule_prob, 0.85)
    elif b >= 140.0 or pre_diab > 0 or gest_diab > 0:
        rule_prob = max(rule_prob, 0.70)

    if prev_comp > 0:
        rule_prob = max(rule_prob, 0.65)

    if hr >= 120.0 or (0.0 < hr <= 50.0):
        rule_prob = max(rule_prob, 0.60)

    base_p = float(raw_prob) if raw_prob is not None else 0.0
    final_prob = max(base_p, rule_prob)
    final_pred = 1 if final_prob >= 0.5 else 0
    final_label = "High Risk" if final_pred == 1 else "Low Risk"

    return final_pred, round(final_prob, 4), final_label


def ingest_physical_assessment(
    req: CreatePhysicalAssessmentRequest,
    db_path: Optional[Path] = None
) -> Tuple[Dict[str, Any], bool]:
    """
    Ingests a physical assessment idempotently into the physical_assessment table.
    Enforces clinical safety guardrails so acute vital conditions (hypertensive crisis, severe diabetes)
    are strictly classified as High Risk.
    Returns (assessment_dict, is_duplicate).
    """
    vitals = req.resolve_vitals()
    vitals_dict = {
        "systolic_bp": vitals.systolic_bp,
        "diastolic_bp": vitals.diastolic_bp,
        "blood_sugar": vitals.blood_sugar,
        "previous_complications": vitals.previous_complications,
        "preexisting_diabetes": vitals.preexisting_diabetes,
        "gestational_diabetes": vitals.gestational_diabetes,
        "heart_rate": vitals.heart_rate,
    }
    clin_pred, clin_prob, clin_label = evaluate_clinical_physical_risk(vitals_dict, raw_prob=req.risk_probability)

    final_pred = clin_pred if req.predicted_risk is None or clin_pred == 1 else req.predicted_risk
    final_prob = clin_prob if req.risk_probability is None or clin_prob > req.risk_probability else req.risk_probability
    final_label = "High Risk" if final_pred == 1 else "Low Risk"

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
        "predicted_risk": final_pred,
        "risk_probability": final_prob,
        "prediction_label": final_label,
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
