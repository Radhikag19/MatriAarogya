"""
schemas.py — Pydantic response models for PHC Overview aggregation APIs.
"""
from typing import List, Dict, Any, Optional
from pydantic import BaseModel, Field


# ── 1. Overview Summary Schemas ───────────────────────────────────────────────

class OverviewSummaryResponse(BaseModel):
    total_registered_patients: int = Field(
        ..., description="Total count of registered maternal patients in PHC catchment"
    )
    patients_requiring_attention: int = Field(
        ..., description="Unique patients with an active recommendation of Emergency, Urgent, or Timely"
    )
    emergency_patient_count: int = Field(
        ..., description="Unique patients whose highest active recommendation priority is Emergency"
    )
    urgent_patient_count: int = Field(
        ..., description="Unique patients whose highest active recommendation priority is Urgent"
    )
    timely_patient_count: int = Field(
        ..., description="Unique patients whose highest active recommendation priority is Timely"
    )
    active_asha_count: int = Field(
        ..., description="Distinct count of active ASHA workers assigned to patients"
    )
    assessment_count: int = Field(
        ..., description="Total qualifying assessments recorded in the selected reporting timeframe"
    )
    reporting_period: Dict[str, Any] = Field(
        default_factory=dict, description="Metadata describing the evaluated reporting timeframe"
    )


# ── 2. Risk Snapshot Schemas ──────────────────────────────────────────────────

class DomainRiskDistribution(BaseModel):
    domain: str = Field(..., description="Risk domain identifier ('physical_risk', 'contextual_risk', 'mental_health')")
    categories: Dict[str, int] = Field(..., description="Distribution breakdown across domain categories")
    highest_risk_category: str = Field(..., description="Name of the highest-risk category in this domain")
    highest_risk_count: int = Field(..., description="Count of patients in the highest-risk category")
    total_assessed: int = Field(..., description="Total patients with valid assessments in this domain")
    total_missing: int = Field(..., description="Total patients with missing or unassessed records in this domain")
    safety_flags_count: Optional[int] = Field(
        None, description="Patients triggering acute clinical safety flags (e.g. Tele-MANAS suicidal ideation)"
    )


class RiskSnapshotResponse(BaseModel):
    total_registered_patients: int = Field(..., description="Total registered cohort size")
    physical_risk: DomainRiskDistribution
    contextual_risk: DomainRiskDistribution
    mental_health: DomainRiskDistribution


# ── 3. Maternal Health Snapshot Schemas ───────────────────────────────────────

class PhysicalHealthSnapshot(BaseModel):
    patients_with_vitals: int
    patients_missing_vitals: int
    risk_distribution: Dict[str, int]
    elevated_bp_count: int
    elevated_blood_sugar_count: int


class MentalHealthSnapshot(BaseModel):
    patients_screened: int
    patients_unscreened: int
    severity_distribution: Dict[str, int]
    at_risk_count: int
    safety_flags_count: int


class NutritionSnapshot(BaseModel):
    patients_assessed: int
    patients_unassessed: int
    adequacy_summary: Dict[str, int]
    severe_gaps_count: int


class ImmunizationSnapshot(BaseModel):
    td1_status: Dict[str, int]
    td2_status: Dict[str, int]
    td_booster_status: Dict[str, int]
    cohort_status: Dict[str, int]


class HealthSnapshotResponse(BaseModel):
    total_registered_patients: int
    physical_health: PhysicalHealthSnapshot
    mental_health: MentalHealthSnapshot
    nutrition: NutritionSnapshot
    immunization: ImmunizationSnapshot


# ── 4. Recent Trends Schemas ──────────────────────────────────────────────────

class TrendDomainFlags(BaseModel):
    physical_flagged: int
    contextual_flagged: int
    mental_health_flagged: int


class TrendPeriodBucket(BaseModel):
    period_label: str = Field(..., description="ISO period label (e.g., '2026-W46' or '2026-11')")
    start_date: str = Field(..., description="Bucket start date (YYYY-MM-DD)")
    end_date: str = Field(..., description="Bucket end date (YYYY-MM-DD)")
    qualifying_assessments_count: int = Field(
        ..., description="Total qualifying assessment records logged during this period"
    )
    distinct_patients_flagged: int = Field(
        ..., description="Count of distinct unique patients flagged with elevated risk during this period"
    )
    domain_flags: TrendDomainFlags


class TrendsResponse(BaseModel):
    period_type: str = Field(..., description="'weekly' or 'monthly'")
    buckets: List[TrendPeriodBucket]


# ── 5. Priority Patients Schemas ──────────────────────────────────────────────

class PriorityPatientItem(BaseModel):
    patient_id: int
    name: str
    age: Optional[int] = None
    pregnancy_status: str
    priority_level: str = Field(..., description="'emergency', 'urgent', or 'timely'")
    recommendation_title: str
    action_text: str
    domain: str = Field(..., description="'mental_health', 'physical', 'nutrition', or 'immunization'")
    assessment_date: Optional[str] = None
    assigned_asha_id: Optional[str] = None
    asha_display_name: Optional[str] = None
    action_id: str
    navigation_url: str


class PriorityPatientsResponse(BaseModel):
    priority_patients: List[PriorityPatientItem]
    total_priority_count: int
