"""
service.py — Maternal Immunization Status Evaluation Service.

Calculates:
1. Maternal UIP Td vaccination status (Td-1, Td-2, Td-Booster) according to
   the Universal Immunization Programme (UIP) India guidelines.
2. Additional maternal recommendations (Tdap/Pertussis, Seasonal Inactivated Influenza).
3. Maternal Hepatitis B (HBsAg) screening & referral tracking.
4. Maternal tetanus protection review.
"""
from typing import List, Dict, Any, Optional
from datetime import date, datetime, timedelta

from .schedule import SCHEDULE_METADATA, VACCINE_DEFINITIONS, SCREENING_DEFINITIONS
from .schemas import (
    CreateImmunizationRecordRequest,
    VaccineDoseStatus,
    MaternalScreeningStatus,
    TetanusProtectionReviewStatus,
    PatientImmunizationStatusResponse,
)
from app.mental_health import store


def evaluate_patient_immunization_status(
    patient_id: int,
    records: Optional[List[Dict[str, Any]]] = None
) -> PatientImmunizationStatusResponse:
    patient = store.get_patient(patient_id)
    if not patient:
        raise ValueError(f"Patient ID {patient_id} not found")

    if records is None:
        records = store.get_immunization_records(patient_id)

    # Find patient's latest visit to get gestational age if available
    latest_visit = store.get_latest_visit(patient_id)
    gestational_age = latest_visit.get("gestational_age") if latest_visit else None
    
    # Fallback to latest nutrition assessment if visit did not have gestational age
    if gestational_age is None:
        nutr = store.get_latest_nutrition_assessment(patient_id)
        if nutr and nutr.get("gestational_age"):
            gestational_age = nutr.get("gestational_age")

    pregnancy_status = patient.get("pregnancy_status", "pregnant")

    # Group records by vaccine name while preserving multiple records for seasonal vaccines
    rec_by_vaccine: Dict[str, Dict[str, Any]] = {}
    records_by_vaccine_list: Dict[str, List[Dict[str, Any]]] = {}
    for r in records:
        v_name = r["vaccine_name"]
        rec_by_vaccine[v_name] = r  # latest record for that vaccine
        records_by_vaccine_list.setdefault(v_name, []).append(r)

    uip_dose_statuses: List[VaccineDoseStatus] = []
    actions: List[str] = []

    # ── SECTION 1: UIP MATERNAL TD SCHEDULE (Td-1, Td-2, Td-Booster) ──────────
    # Check for Td-Booster pathway first (if mother received Td in pregnancy within last 3 years)
    has_booster = "Td-Booster" in rec_by_vaccine
    booster_rec = rec_by_vaccine.get("Td-Booster")

    if has_booster and booster_rec.get("status") == "completed":
        uip_dose_statuses.append(
            VaccineDoseStatus(
                vaccine_name="Td-Booster",
                dose_number=1,
                status="completed",
                administration_date=booster_rec.get("administration_date"),
                confirmation_source=booster_rec.get("confirmation_source"),
                card_verified=bool(booster_rec.get("card_verified")),
                status_label="Completed (Protected for Current Pregnancy)",
                action_required=None,
                category="uip_maternal",
                is_uip=True,
                recommendation_type="mandatory_uip",
            )
        )
        uip_dose_statuses.append(
            VaccineDoseStatus(
                vaccine_name="Td-1",
                dose_number=1,
                status="not_indicated",
                status_label="Not Indicated (Booster Route Active)",
                action_required=None,
                category="uip_maternal",
                is_uip=True,
                recommendation_type="mandatory_uip",
            )
        )
        uip_dose_statuses.append(
            VaccineDoseStatus(
                vaccine_name="Td-2",
                dose_number=2,
                status="not_indicated",
                status_label="Not Indicated (Booster Route Active)",
                action_required=None,
                category="uip_maternal",
                is_uip=True,
                recommendation_type="mandatory_uip",
            )
        )
        overall_compliance = "fully_protected"
        actions.append("✓ Immunization Complete: Mother received Td-Booster. Fully protected for this pregnancy.")
    else:
        # Standard 2-dose Td pathway
        td1_rec = rec_by_vaccine.get("Td-1")
        td2_rec = rec_by_vaccine.get("Td-2")

        # ── Evaluate Td-1 ─────────────────────────────────────────────────────
        if td1_rec and td1_rec.get("status") == "completed":
            td1_status = "completed"
            td1_label = "Completed"
            td1_act = None
            if not td1_rec.get("card_verified"):
                td1_label += " (Verbal - Card Verification Pending)"
                actions.append("📋 Verify MCP Card: Td-1 was reported verbally. Check mother's MCP card or ANM register to confirm.")
        elif td1_rec and td1_rec.get("status") == "unknown":
            td1_status = "unknown"
            td1_label = "Documentation Unknown"
            td1_act = "Verify immunization status with ANM or facility register."
            actions.append("❓ Td-1 Unknown: Check with ANM if mother received Td-1 earlier.")
        else:
            # Not completed yet
            if gestational_age and gestational_age > 16:
                td1_status = "overdue"
                td1_label = f"Overdue (Gestational Week {gestational_age})"
                td1_act = "Urgent: Coordinate with ANM to administer Td-1 at next VHND."
                actions.append(f"⚠️ Td-1 Overdue: Mother is in week {gestational_age}. Coordinate with ANM to give Td-1 immediately.")
            else:
                td1_status = "due"
                td1_label = "Due Early in Pregnancy"
                td1_act = "Schedule Td-1 with ANM at upcoming Village Health and Nutrition Day (VHND)."
                actions.append("📅 Schedule Td-1: Arrange Td-1 vaccination at the nearest VHND or Anganwadi center.")

        uip_dose_statuses.append(
            VaccineDoseStatus(
                vaccine_name="Td-1",
                dose_number=1,
                status=td1_status,
                administration_date=td1_rec.get("administration_date") if td1_rec else None,
                confirmation_source=td1_rec.get("confirmation_source") if td1_rec else None,
                card_verified=bool(td1_rec.get("card_verified")) if td1_rec else False,
                next_due_date=td1_rec.get("next_due_date") if td1_rec else None,
                status_label=td1_label,
                action_required=td1_act,
                category="uip_maternal",
                is_uip=True,
                recommendation_type="mandatory_uip",
            )
        )

        # ── Evaluate Td-2 ─────────────────────────────────────────────────────
        if td2_rec and td2_rec.get("status") == "completed":
            td2_status = "completed"
            td2_label = "Completed"
            td2_act = None
            if not td2_rec.get("card_verified"):
                td2_label += " (Verbal - Verification Pending)"
                actions.append("📋 Verify MCP Card: Check card to confirm Td-2 dose date.")
        elif td1_status != "completed":
            td2_status = "not_indicated"
            td2_label = "Awaiting Td-1 Completion"
            td2_act = "Administer Td-1 first; Td-2 is due 4 weeks after Td-1."
        else:
            # Td-1 is completed. Check interval to determine if Td-2 is due or overdue
            td1_date = None
            if td1_rec and td1_rec.get("administration_date"):
                try:
                    td1_date = date.fromisoformat(td1_rec["administration_date"])
                except Exception:
                    pass

            if td1_date:
                days_since_td1 = (date.today() - td1_date).days
                if days_since_td1 < 28:
                    days_remaining = 28 - days_since_td1
                    td2_status = "due"
                    td2_label = f"Due in {days_remaining} days"
                    td2_act = f"Schedule Td-2 dose on {(td1_date + timedelta(days=28)).isoformat()}."
                    actions.append(f"📅 Plan Td-2: Dose will be due on {(td1_date + timedelta(days=28)).isoformat()} (4 weeks after Td-1).")
                elif days_since_td1 <= 56:
                    td2_status = "due"
                    td2_label = "Due Now (Eligible for Dose 2)"
                    td2_act = "Administer Td-2 dose at upcoming VHND."
                    actions.append("💉 Td-2 Due Now: 4 weeks have passed since Td-1. Mobilize mother for Td-2 at next VHND.")
                else:
                    td2_status = "overdue"
                    td2_label = f"Overdue ({days_since_td1} days since Td-1)"
                    td2_act = "Urgent: Arrange Td-2 dose with ANM to complete protection."
                    actions.append(f"⚠️ Td-2 Overdue: More than 8 weeks since Td-1. Coordinate immediate Td-2 vaccination with ANM.")
            else:
                td2_status = "due"
                td2_label = "Due 4 weeks after Td-1"
                td2_act = "Schedule Td-2 4 weeks following Td-1 date."

        uip_dose_statuses.append(
            VaccineDoseStatus(
                vaccine_name="Td-2",
                dose_number=2,
                status=td2_status,
                administration_date=td2_rec.get("administration_date") if td2_rec else None,
                confirmation_source=td2_rec.get("confirmation_source") if td2_rec else None,
                card_verified=bool(td2_rec.get("card_verified")) if td2_rec else False,
                next_due_date=td2_rec.get("next_due_date") if td2_rec else None,
                status_label=td2_label,
                action_required=td2_act,
                category="uip_maternal",
                is_uip=True,
                recommendation_type="mandatory_uip",
            )
        )

        # Determine overall UIP compliance (Mandatory UIP schedule only)
        if td1_status == "completed" and td2_status == "completed":
            overall_compliance = "fully_protected"
            actions.append("✓ Immunization Complete: Both Td-1 and Td-2 documented. Mother is protected against tetanus.")
        elif any(s.status == "overdue" for s in uip_dose_statuses):
            overall_compliance = "action_needed"
        elif any(s.status == "unknown" for s in uip_dose_statuses):
            overall_compliance = "history_unknown"
        else:
            overall_compliance = "partially_protected"

    # ── SECTION 2: ADDITIONAL MATERNAL VACCINES (Tdap & Influenza) ────────────
    additional_vaccines: List[VaccineDoseStatus] = []

    # ── Evaluate Tdap ─────────────────────────────────────────────────────────
    tdap_rec = rec_by_vaccine.get("Tdap")
    tdap_def = VACCINE_DEFINITIONS["Tdap"]
    window_start = tdap_def["gestational_window_start_weeks"]  # 27
    window_end = tdap_def["gestational_window_end_weeks"]      # 36
    due_soon_threshold = tdap_def.get("due_soon_threshold_weeks", 2)  # 2 weeks before 27

    if tdap_rec and tdap_rec.get("status") == "completed":
        tdap_status = "completed"
        tdap_label = "Completed"
        if not tdap_rec.get("card_verified"):
            tdap_label += " (Verbal - Verification Pending)"
        tdap_act = None
    else:
        # Evaluate eligibility window using gestational_age
        if gestational_age is None:
            tdap_status = "optional"
            tdap_label = "Recommended Window: Weeks 27-36 (Gestational Age Unknown)"
            tdap_act = "Verify gestational age to determine Tdap eligibility window (optimal: 27w0d - 36w6d)."
        elif gestational_age < (window_start - due_soon_threshold):  # < 25 weeks
            tdap_status = "optional"
            tdap_label = f"Upcoming Window (Current: Week {gestational_age}, Eligible at Week 27)"
            tdap_act = f"Additional recommendation: Tdap optimal window is 27w0d - 36w6d. Plan discussion ahead of week 27."
        elif (window_start - due_soon_threshold) <= gestational_age < window_start:  # 25 <= ga < 27
            tdap_status = "due_soon"
            tdap_label = f"Due Soon (Current: Week {gestational_age} — Window Opens at Week 27)"
            tdap_act = f"Additional recommendation: Tdap eligibility window opens in {window_start - gestational_age} week(s). Prepare counseling."
        elif window_start <= gestational_age <= window_end:  # 27 <= ga <= 36
            tdap_status = "due"
            tdap_label = f"Due / Recommended in Window (Week {gestational_age} of 27-36)"
            tdap_act = "Additional recommendation: Mother is in optimal 27-36 week window for passive pertussis antibody transfer to newborn."
            actions.append(f"💉 Tdap Recommended: Mother in week {gestational_age} (optimal window 27-36w). Discuss pertussis vaccination with Medical Officer.")
        else:  # gestational_age > 36
            tdap_status = "clinician_review_required"
            tdap_label = f"Optimal Window Passed (Week {gestational_age} > 36) — Clinician Review Required"
            tdap_act = "Optimal 27-36 week window has passed. Clinician review required to determine if late administration is indicated."
            actions.append(f"⚠️ Tdap Window Passed: Mother is in week {gestational_age} (> 36w). Clinician review needed for pertussis vaccination.")

    additional_vaccines.append(
        VaccineDoseStatus(
            vaccine_name="Tdap",
            dose_number=1,
            status=tdap_status,
            administration_date=tdap_rec.get("administration_date") if tdap_rec else None,
            confirmation_source=tdap_rec.get("confirmation_source") if tdap_rec else None,
            card_verified=bool(tdap_rec.get("card_verified")) if tdap_rec else False,
            next_due_date=tdap_rec.get("next_due_date") if tdap_rec else None,
            status_label=tdap_label,
            action_required=tdap_act,
            category="additional_maternal",
            season_label=None,
            eligibility_window="27w0d - 36w6d",
            gestational_week_current=gestational_age,
            is_uip=False,
            recommendation_type="additional_recommendation",
            clinician_review_required=(tdap_status == "clinician_review_required"),
        )
    )

    # ── Evaluate Influenza ────────────────────────────────────────────────────
    flu_records = records_by_vaccine_list.get("Influenza", [])
    flu_def = VACCINE_DEFINITIONS["Influenza"]
    default_season = flu_def.get("current_season_default", "2024-2025")

    # Check if there is a record for the current season
    current_season_rec = next((r for r in flu_records if r.get("season_label") == default_season or (not r.get("season_label") and r.get("status") == "completed")), None)
    latest_flu_rec = flu_records[-1] if flu_records else None

    if current_season_rec and current_season_rec.get("status") == "completed":
        flu_status = "completed"
        flu_label = f"Completed for {current_season_rec.get('season_label') or default_season} Season"
        flu_act = None
    elif latest_flu_rec and latest_flu_rec.get("status") == "completed" and latest_flu_rec.get("season_label") != default_season:
        # Completed for a previous season
        flu_status = "optional"
        flu_label = f"Prior Season Recorded ({latest_flu_rec.get('season_label')}) — Seasonal Reassessment Advised"
        flu_act = f"Annual seasonal reassessment recommended. Check if active influenza circulation is present in current ({default_season}) season."
    else:
        flu_status = "optional"
        flu_label = "Optional Seasonal Inactivated Vaccine (Any Trimester)"
        flu_act = "Additional seasonal recommendation: Inactivated influenza vaccine is safe at any stage of pregnancy if local virus circulation is active."

    additional_vaccines.append(
        VaccineDoseStatus(
            vaccine_name="Influenza",
            dose_number=1,
            status=flu_status,
            administration_date=current_season_rec.get("administration_date") if current_season_rec else (latest_flu_rec.get("administration_date") if latest_flu_rec else None),
            confirmation_source=current_season_rec.get("confirmation_source") if current_season_rec else (latest_flu_rec.get("confirmation_source") if latest_flu_rec else None),
            card_verified=bool(current_season_rec.get("card_verified")) if current_season_rec else (bool(latest_flu_rec.get("card_verified")) if latest_flu_rec else False),
            next_due_date=None,
            status_label=flu_label,
            action_required=flu_act,
            category="additional_maternal",
            season_label=current_season_rec.get("season_label") if current_season_rec else default_season,
            eligibility_window="Any Trimester (Seasonal Circulation)",
            gestational_week_current=gestational_age,
            is_uip=False,
            recommendation_type="additional_recommendation",
            clinician_review_required=True,
        )
    )

    # ── SECTION 3: MATERNAL SCREENING (HBsAg) & TETANUS PROTECTION REVIEW ─────
    screening_records_list: List[MaternalScreeningStatus] = []
    
    # Fetch maternal screening records from store
    m_screenings = store.get_maternal_screening_records(patient_id)
    hbsag_rec = next((s for s in reversed(m_screenings) if s.get("screening_type") == "HBsAg"), None)

    if hbsag_rec:
        s_status = hbsag_rec.get("screening_status", "completed")
        s_res = hbsag_rec.get("screening_result", "not_available")
        ref_status = hbsag_rec.get("referral_status", "not_required")

        if s_res == "positive":
            hbsag_label = "HBsAg Positive (Clinical Follow-up & Institutional Referral Required)"
            hbsag_act = "Urgent: Immediate specialist/gastro referral. Ensure delivery planned at facility with birth-dose Hepatitis B vaccine and HBIG."
            hbsag_reminder = "Ensure delivery planned at tertiary/FRU facility with 24-hr HBIG and Hep B birth dose availability."
            actions.append("🚨 HBsAg Positive: Immediate institutional referral required. Coordinate delivery at facility equipped with HBIG and birth-dose Hep B vaccine.")
        elif s_res == "negative":
            hbsag_label = "HBsAg Negative (Screening Completed)"
            hbsag_act = None
            hbsag_reminder = None
        elif s_res == "inconclusive":
            hbsag_label = "HBsAg Inconclusive (Repeat Blood Test Required)"
            hbsag_act = "Repeat maternal HBsAg testing at certified diagnostic laboratory."
            hbsag_reminder = None
            actions.append("📋 HBsAg Inconclusive: Arrange repeat maternal HBsAg blood screening test.")
        else:
            hbsag_label = f"HBsAg Screening {s_status.capitalize()}"
            hbsag_act = "Ensure HBsAg test result is documented once available from laboratory."
            hbsag_reminder = None
            if s_status == "pending":
                actions.append("📋 HBsAg Screening Pending: Verify maternal blood test results at next visit.")

        screening_records_list.append(
            MaternalScreeningStatus(
                screening_type="HBsAg",
                screening_date=hbsag_rec.get("screening_date"),
                screening_status=s_status,
                screening_result=s_res,
                verification_source=hbsag_rec.get("verification_source"),
                referral_status=ref_status,
                referral_date=hbsag_rec.get("referral_date"),
                follow_up_notes=hbsag_rec.get("follow_up_notes"),
                status_label=hbsag_label,
                action_required=hbsag_act,
                delivery_facility_reminder=hbsag_reminder,
                recorded_at=hbsag_rec.get("recorded_at"),
            )
        )
    else:
        # No HBsAg screening documented yet
        screening_records_list.append(
            MaternalScreeningStatus(
                screening_type="HBsAg",
                screening_date=None,
                screening_status="pending",
                screening_result="not_available",
                verification_source=None,
                referral_status="not_required",
                referral_date=None,
                follow_up_notes=None,
                status_label="HBsAg Screening Not Documented (Pending)",
                action_required="Screening for Hepatitis B surface antigen (HBsAg) is recommended during early antenatal care.",
                delivery_facility_reminder=None,
                recorded_at=None,
            )
        )
        actions.append("📋 HBsAg Screening: Document maternal Hepatitis B blood screening status.")

    # ── Maternal Tetanus Protection Review ────────────────────────────────────
    completed_td_names = [d.vaccine_name for d in uip_dose_statuses if d.status == "completed"]
    history_known = len(completed_td_names) > 0
    verified_doc = history_known and all(d.card_verified for d in uip_dose_statuses if d.status == "completed")
    has_overdue_td = any(d.status == "overdue" for d in uip_dose_statuses)

    # Check for explicit review record
    tet_review_rec = next((s for s in reversed(m_screenings) if s.get("screening_type") == "tetanus_review"), None)
    concern_reported = bool(tet_review_rec.get("clinical_concern_reported")) if tet_review_rec else False
    review_req = bool(tet_review_rec.get("clinician_review_required")) if tet_review_rec else (has_overdue_td or (history_known and not verified_doc) or concern_reported)

    if history_known and verified_doc and not concern_reported:
        review_summary = f"Verified documentation of maternal Td protection on physical card ({', '.join(completed_td_names)})."
        review_act = None
    elif history_known and not verified_doc:
        review_summary = f"Maternal Td reported verbally ({', '.join(completed_td_names)}). Physical MCP card verification pending."
        review_act = "Verify mother's physical MCP card or ANM register to confirm documented dose dates."
    elif has_overdue_td:
        review_summary = "Maternal Td schedule is overdue. Risk of incomplete tetanus and diphtheria protection."
        review_act = "Urgent: Arrange due Td vaccination with ANM at upcoming VHND."
    else:
        review_summary = "No documented maternal tetanus vaccination history for current pregnancy."
        review_act = "Review prior vaccination history and schedule Td-1 at earliest ANC contact."

    tetanus_review = TetanusProtectionReviewStatus(
        history_known=history_known,
        verified_documentation=verified_doc,
        doses_documented=completed_td_names,
        clinical_concern_reported=concern_reported,
        clinician_review_required=review_req,
        review_summary=review_summary,
        action_required=review_act,
    )

    # Backward-compatible doses list: UIP doses followed by additional recommendations
    all_doses_combined = list(uip_dose_statuses) + list(additional_vaccines)

    return PatientImmunizationStatusResponse(
        patient_id=patient_id,
        gestational_age_weeks=gestational_age,
        pregnancy_status=pregnancy_status,
        schedule_version=SCHEDULE_METADATA["version"],
        overall_compliance=overall_compliance,
        doses=all_doses_combined,
        asha_action_checklist=actions,
        disclaimer=(
            "Note for ASHA Worker: Maternal UIP tracking follows the National Immunization Schedule (MoHFW India). "
            "Tdap and Inactivated Influenza are additional recommendations requiring clinical confirmation. "
            "All vaccines must be administered by a qualified ANM or Medical Officer. "
            "HBsAg screening is an essential antenatal screening indicator."
        ),
        uip_doses=uip_dose_statuses,
        additional_vaccines=additional_vaccines,
        screening_records=screening_records_list,
        tetanus_protection_review=tetanus_review,
    )
