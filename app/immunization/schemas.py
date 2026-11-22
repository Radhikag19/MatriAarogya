"""
schemas.py — Pydantic schemas for maternal vaccination, screening and prophylaxis tracking.
"""
from typing import Optional, List, Dict, Any
from datetime import date
from pydantic import BaseModel, Field


class CreateImmunizationRecordRequest(BaseModel):
    patient_id: int
    visit_id: Optional[int] = None
    vaccine_name: str = Field(..., description="Td-1, Td-2, Td-Booster, Tdap, or Influenza")
    dose_number: int = Field(1, ge=1, le=5)
    status: str = Field("completed", description="completed, due, overdue, not_indicated, declined, unknown")
    administration_date: Optional[date] = None
    confirmation_source: str = Field("mcp_card", description="mcp_card, facility_register, verbal_recall, unverified")
    card_verified: bool = Field(True, description="Physical Mother & Child Protection (MCP) card verified")
    next_due_date: Optional[date] = None
    notes: Optional[str] = None
    category: Optional[str] = Field("uip_maternal", description="uip_maternal or additional_maternal")
    season_label: Optional[str] = Field(None, description="e.g. 2024-2025 for seasonal influenza")


class CreateMaternalScreeningRequest(BaseModel):
    patient_id: int
    visit_id: Optional[int] = None
    screening_type: str = Field("HBsAg", description="HBsAg or tetanus_review")
    screening_date: Optional[date] = None
    screening_status: str = Field("completed", description="pending, completed, unavailable")
    screening_result: str = Field("not_available", description="positive, negative, inconclusive, not_available")
    verification_source: str = Field("mcp_card", description="mcp_card, facility_register, lab_report, verbal_recall, unverified")
    referral_status: str = Field("not_required", description="not_required, pending, referred, completed")
    referral_date: Optional[date] = None
    follow_up_notes: Optional[str] = None
    clinical_concern_reported: bool = False
    clinician_review_required: bool = False


class MaternalScreeningStatus(BaseModel):
    screening_type: str = "HBsAg"
    screening_date: Optional[str] = None
    screening_status: str = "pending"  # pending, completed, unavailable
    screening_result: str = "not_available"  # positive, negative, inconclusive, not_available
    verification_source: Optional[str] = None
    referral_status: str = "not_required"  # not_required, pending, referred, completed
    referral_date: Optional[str] = None
    follow_up_notes: Optional[str] = None
    status_label: str
    action_required: Optional[str] = None
    delivery_facility_reminder: Optional[str] = None
    recorded_at: Optional[str] = None


class TetanusProtectionReviewStatus(BaseModel):
    history_known: bool = False
    verified_documentation: bool = False
    doses_documented: List[str] = Field(default_factory=list)
    clinical_concern_reported: bool = False
    clinician_review_required: bool = False
    review_summary: str
    action_required: Optional[str] = None


class VaccineDoseStatus(BaseModel):
    vaccine_name: str
    dose_number: int
    status: str  # "completed", "due", "due_soon", "overdue", "optional", "not_indicated", "clinician_review_required", "unknown"
    administration_date: Optional[str] = None
    confirmation_source: Optional[str] = None
    card_verified: bool = False
    next_due_date: Optional[str] = None
    status_label: str
    action_required: Optional[str] = None
    category: Optional[str] = "uip_maternal"
    season_label: Optional[str] = None
    eligibility_window: Optional[str] = None
    gestational_week_current: Optional[int] = None
    is_uip: bool = True
    recommendation_type: str = "mandatory_uip"  # "mandatory_uip" vs "additional_recommendation"
    clinician_review_required: bool = False


class PatientImmunizationStatusResponse(BaseModel):
    patient_id: int
    gestational_age_weeks: Optional[int]
    pregnancy_status: str
    schedule_version: str
    overall_compliance: str  # "fully_protected", "partially_protected", "action_needed", "history_unknown"
    doses: List[VaccineDoseStatus]
    asha_action_checklist: List[str]
    disclaimer: str
    uip_doses: List[VaccineDoseStatus] = Field(default_factory=list)
    additional_vaccines: List[VaccineDoseStatus] = Field(default_factory=list)
    screening_records: List[MaternalScreeningStatus] = Field(default_factory=list)
    tetanus_protection_review: Optional[TetanusProtectionReviewStatus] = None
