"""
schemas.py — Pydantic request and response schemas for Canonical Physical Health Assessments.
Standardized strictly on Blood Sugar in mg/dL.
"""
from typing import Optional, Dict, Any, List
from pydantic import BaseModel, Field, field_validator
import uuid


class PhysicalVitalsInput(BaseModel):
    age: int = Field(..., ge=10, le=80, description="Mother's age in years (10-80)")
    systolic_bp: float = Field(..., ge=50.0, le=250.0, description="Systolic Blood Pressure in mmHg")
    diastolic_bp: float = Field(..., ge=30.0, le=160.0, description="Diastolic Blood Pressure in mmHg")
    blood_sugar: float = Field(..., ge=20.0, le=600.0, description="Blood Sugar / Glucose in mg/dL (20-600)")
    body_temp: Optional[float] = Field(None, ge=90.0, le=110.0, description="Body Temperature in Fahrenheit")
    bmi: float = Field(..., ge=10.0, le=60.0, description="Body Mass Index in kg/m²")
    heart_rate: float = Field(..., ge=30.0, le=220.0, description="Resting Heart Rate in bpm")
    previous_complications: int = Field(0, ge=0, le=1, description="Previous pregnancy complications (0 or 1)")
    preexisting_diabetes: int = Field(0, ge=0, le=1, description="Pre-existing diabetes indicator (0 or 1)")
    gestational_diabetes: int = Field(0, ge=0, le=1, description="Gestational diabetes indicator (0 or 1)")
    mental_health: int = Field(0, ge=0, le=1, description="Depression / Anxiety indicator (0 or 1)")


class CreatePhysicalAssessmentRequest(BaseModel):
    client_assessment_uuid: str = Field(..., description="Client-generated unique assessment UUIDv4")
    patient_id: int = Field(..., description="Backend patient ID referencing patient registry")
    visit_id: Optional[int] = Field(None, description="Optional associated clinical visit ID")

    # Supports either nested `vitals` object or flat feature inputs
    vitals: Optional[PhysicalVitalsInput] = None

    age: Optional[int] = Field(None, ge=10, le=80)
    systolic_bp: Optional[float] = Field(None, ge=50.0, le=250.0)
    diastolic_bp: Optional[float] = Field(None, ge=30.0, le=160.0)
    blood_sugar: Optional[float] = Field(None, ge=20.0, le=600.0, description="Blood Sugar in mg/dL")
    body_temp: Optional[float] = Field(None, ge=90.0, le=110.0)
    bmi: Optional[float] = Field(None, ge=10.0, le=60.0)
    heart_rate: Optional[float] = Field(None, ge=30.0, le=220.0)
    previous_complications: Optional[int] = Field(0, ge=0, le=1)
    preexisting_diabetes: Optional[int] = Field(0, ge=0, le=1)
    gestational_diabetes: Optional[int] = Field(0, ge=0, le=1)
    mental_health: Optional[int] = Field(0, ge=0, le=1)

    predicted_risk: int = Field(..., ge=0, le=1, description="Binary classification: 0 (Low Risk) or 1 (High Risk)")
    risk_probability: float = Field(..., ge=0.0, le=1.0, description="Continuous model probability [0.0, 1.0]")
    prediction_label: Optional[str] = Field(None, description="Human-readable label: 'Low Risk' or 'High Risk'")
    prediction_source: str = Field("android_offline_tflite", description="Origin of prediction")
    model_name: Optional[str] = Field("Improved Keras Maternal Risk Classifier", description="Model identifier")
    model_version: Optional[str] = Field("v2_10feature_ann", description="Model version")
    assessment_timestamp: str = Field(..., description="ISO 8601 timestamp when vitals were measured")

    @field_validator("client_assessment_uuid")
    @classmethod
    def validate_uuid_format(cls, v):
        try:
            uuid.UUID(str(v))
            return str(v).lower()
        except (ValueError, AttributeError):
            raise ValueError("client_assessment_uuid must be a valid UUID format.")

    def resolve_vitals(self) -> PhysicalVitalsInput:
        if self.vitals is not None:
            return self.vitals
        missing = []
        if self.age is None: missing.append("age")
        if self.systolic_bp is None: missing.append("systolic_bp")
        if self.diastolic_bp is None: missing.append("diastolic_bp")
        if self.blood_sugar is None: missing.append("blood_sugar")
        if self.bmi is None: missing.append("bmi")
        if self.heart_rate is None: missing.append("heart_rate")

        if missing:
            raise ValueError(f"Missing required physical vital fields: {', '.join(missing)}")

        return PhysicalVitalsInput(
            age=self.age,
            systolic_bp=self.systolic_bp,
            diastolic_bp=self.diastolic_bp,
            blood_sugar=self.blood_sugar,
            body_temp=self.body_temp,
            bmi=self.bmi,
            heart_rate=self.heart_rate,
            previous_complications=self.previous_complications or 0,
            preexisting_diabetes=self.preexisting_diabetes or 0,
            gestational_diabetes=self.gestational_diabetes or 0,
            mental_health=self.mental_health or 0,
        )


class PhysicalAssessmentResponse(BaseModel):
    assessment_id: str
    client_assessment_uuid: str
    patient_id: int
    visit_id: Optional[int] = None
    age: int
    systolic_bp: float
    diastolic_bp: float
    blood_sugar: float
    blood_sugar_unit: str = "mg/dL"
    body_temp: Optional[float] = None
    bmi: float
    heart_rate: float
    previous_complications: int
    preexisting_diabetes: int
    gestational_diabetes: int
    mental_health: int
    predicted_risk: int
    risk_probability: float
    prediction_label: str
    prediction_source: str
    model_name: str
    model_version: str
    assessment_timestamp: str
    created_at: str
    synced_at: str
    sync_status: str
    explanation_status: str
    is_duplicate: bool = False
    explanation: Optional[Dict[str, Any]] = None


class GenerateExplanationResponse(BaseModel):
    assessment_id: str
    patient_id: int
    status: str  # COMPLETED or FAILED
    discrepancy: float
    explanation: Optional[Dict[str, Any]] = None
    message: str
    error_details: Optional[str] = None
