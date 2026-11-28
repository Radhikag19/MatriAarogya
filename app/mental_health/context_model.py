"""
context_model.py — the "contextual risk" component.

IMPORTANT NAMING NOTE: this is deliberately NOT called a "future risk" or
"postpartum risk" model anywhere in this module or its outputs. It predicts
depression-risk likelihood from background/contextual factors alone (no
symptom items), trained and cross-validated on cross-sectional PERI_DEP data
(mean AUC 0.80, 5-fold CV — see /pipeline/README.md and
docs/mental_health_architecture.md §2 for why "future/postpartum" would be
an unsupported claim given the available data).

Loads the artifacts already trained and validated in the separate pipeline
work (context_risk_model.py) rather than retraining at app startup.
"""
from pathlib import Path
from typing import Dict, Optional, Any
import joblib
import numpy as np
import pandas as pd
from .imputer import impute_demographic_context, CONTEXT_CATEGORICAL, CONTEXT_NUMERIC

ARTIFACT_DIR = Path(__file__).resolve().parent / "artifacts"
MODEL_VERSION = "context_rf_v1_periDep"

_encoder = None
_num_scaler = None
_model = None


def _load():
    global _encoder, _num_scaler, _model
    if _encoder is None:
        _encoder = joblib.load(ARTIFACT_DIR / "context_encoder.pkl")
    if _num_scaler is None:
        _num_scaler = joblib.load(ARTIFACT_DIR / "context_num_scaler.pkl")
    if _model is None:
        _model = joblib.load(ARTIFACT_DIR / "context_model_random_forest.pkl")


RISK_CATEGORY_THRESHOLDS = [
    (0.0, 0.50, "Low"),
    (0.50, 0.57, "Moderate"),
    (0.57, 1.01, "Elevated"),
]  # Calibrated cutoffs aligned to the balanced RandomForest predicted probability
   # distribution while retaining Low / Moderate / Elevated tiers.


_CATEGORY_SYNONYMS: Dict[str, Dict[str, str]] = {
    "Female Education": {
        "Illiterate": "Uneducated",
        "Secondary": "Matric",
        "Higher Secondary": "Intermediate",
        "Graduate": "Graduation",
        "Postgraduate": "Graduation",
        "None": "Uneducated",
    },
    "Husband Education": {
        "Illiterate": "Uneducated",
        "Secondary": "Matric",
        "Higher Secondary": "Intermediate",
        "Graduate": "Graduation",
        "Postgraduate": "Graduation",
        "None": "Uneducated",
    },
    "Working Status": {
        "Employed": "Working Lady",
        "Working": "Working Lady",
        "Unemployed": "Housewife",
    },
    "Relationship with Mother in-law": {
        "Fair": "Moderate",
        "Average": "Moderate",
        "Bad": "Poor",
        "Strained": "Poor",
    },
    "Physical Health ": {
        "Good": "Healthy",
        "Normal": "Healthy",
        "Fair": "Healthy",
        "Poor": "Disable",
        "Unhealthy": "Disable",
    },
    "Current Appereance Acceptance": {
        "Satisfied": "Yes",
        "Accepted": "Yes",
        "Unsatisfied": "No",
        "Not Satisfied": "No",
    },
}


def _normalize_for_encoder(col: str, val: Any) -> Any:
    """Maps external UI/DB label synonyms to exact categories expected by context_encoder.pkl."""
    if not isinstance(val, str):
        return val
    stripped = val.strip()
    return _CATEGORY_SYNONYMS.get(col, {}).get(stripped, val)


def predict_context_risk(context: Optional[Dict[str, Any]], age: Optional[float] = None) -> dict:
    """
    context: dict with keys from CONTEXT_CATEGORICAL + CONTEXT_NUMERIC.
    age: patient age (numeric feature the model was trained with).
    Returns risk probability + category + top contributing factors
    (feature-importance based, not causal — see docs §6).
    Applies MICE & population median/mode imputation for any missing demographic features.
    """
    _load()
    clean_context, clean_age, imputed_fields = impute_demographic_context(context, age)

    cat_row = pd.DataFrame(
        [[_normalize_for_encoder(c, clean_context[c]) for c in CONTEXT_CATEGORICAL]],
        columns=CONTEXT_CATEGORICAL,
    )
    cat_encoded = _encoder.transform(cat_row)
    num_row = pd.DataFrame([[clean_context[c] for c in CONTEXT_NUMERIC] + [clean_age]], columns=CONTEXT_NUMERIC + ["Age"])
    num_scaled = _num_scaler.transform(num_row)
    features = np.column_stack([cat_encoded, num_scaled])

    prob = float(_model.predict_proba(features)[0, 1])
    category = next(cat for lo, hi, cat in RISK_CATEGORY_THRESHOLDS if lo <= prob < hi)

    importances = dict(zip(
        list(_encoder.get_feature_names_out(CONTEXT_CATEGORICAL)) + CONTEXT_NUMERIC + ["Age"],
        _model.feature_importances_,
    ))
    top_factors = sorted(importances.items(), key=lambda x: -x[1])[:5]
    factors_list = [f for f, _ in top_factors]

    # Map raw feature column names to plain language for ASHA workers
    factor_labels = {
        "Relationship with Mother in-law": "Family relationship with in-laws",
        "Sufficient Money for Basic Needs": "Money for basic needs",
        "Male Gender Preference": "Pressure for boy child",
        "Previous Miscarriage": "Past pregnancy loss",
        "Current Appereance Acceptance": "Body changes acceptance",
        "Physical Health ": "General physical health",
        "Female Education": "Mother's education",
        "Husband Education": "Husband's education",
        "Working Status": "Employment status",
        "Family System": "Family living setup",
        "Gravida": "Number of pregnancies",
        "Gestational Age": "Weeks of pregnancy",
        "Number of sons ": "Number of sons",
        "Number of daughters": "Number of daughters",
        "Total Number of Children": "Total number of children",
        "Age": "Mother's age",
    }
    clean_summary_items = []
    for f in factors_list[:3]:
        base = f.split("_")[0].strip()
        clean_summary_items.append(factor_labels.get(f, factor_labels.get(base, f)))
    factors_summary = ", ".join(clean_summary_items)

    explanation = (
        f"Key life factors checked: {factors_summary}. "
        "These factors give helpful background clues for the ASHA worker, but are not a medical diagnosis."
    )

    imputation_applied = len(imputed_fields) > 0
    if imputation_applied:
        clean_imputed = [f.strip() for f in imputed_fields]
        explanation += f" Note: Demographic factor(s) [{', '.join(clean_imputed)}] were not reported and were estimated using calibrated population averages."

    from datetime import datetime
    return {
        "model_name": "ContextualRandomForest",
        "model_version": MODEL_VERSION,
        "risk_probability": round(prob, 4),
        "risk_category": category,
        "top_contributing_factors": factors_list,
        "explanation": explanation,
        "imputation_applied": imputation_applied,
        "imputed_fields": imputed_fields,
        "assessment_timestamp": datetime.now().isoformat(),
    }
