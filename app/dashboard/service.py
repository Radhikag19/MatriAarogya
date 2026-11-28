"""
service.py — Data aggregation services for the PHC Medical Officer Overview Dashboard.

Enforces:
1. Pure read-only aggregation queries against relational schema (store.db).
2. Zero dependency on unlinked/anonymous flat CSV files (e.g., captured_vitals.csv).
3. Strictly separate Physical, Contextual, and Mental Health risk metrics (no combined risk scores).
4. Accurate latest-assessment selection without duplicates across multiple visits.
5. Mutual exclusivity and distinct patient counting for priority attention indicators.
6. Safe zero-division and empty-database handling.
"""
import json
import sqlite3
from datetime import date, datetime, timedelta
from pathlib import Path
from typing import Dict, Any, List, Optional, Set, Tuple

from app.mental_health import store
from .schemas import (
    OverviewSummaryResponse,
    DomainRiskDistribution,
    RiskSnapshotResponse,
    PhysicalHealthSnapshot,
    MentalHealthSnapshot,
    NutritionSnapshot,
    ImmunizationSnapshot,
    HealthSnapshotResponse,
    TrendDomainFlags,
    TrendPeriodBucket,
    TrendsResponse,
    PriorityPatientItem,
    PriorityPatientsResponse,
)


def _is_high_blood_sugar(bs: Optional[float]) -> bool:
    """Evaluates hyperglycemia across canonical mg/dL (>= 140) and legacy mmol/L (>= 7.8)."""
    if bs is None:
        return False
    return bs >= 140.0 if bs > 30.0 else bs >= 7.8


# ── 1. Overview Summary Service ───────────────────────────────────────────────

def get_overview_summary(
    start_date: Optional[str] = None,
    end_date: Optional[str] = None,
    period: Optional[str] = None,
    db_path: Optional[Path] = None,
) -> OverviewSummaryResponse:
    """Computes high-level PHC Overview KPI metrics."""
    if db_path is None:
        db_path = store.DB_PATH
    with store._connect(db_path) as conn:
        # 1. Total registered maternal patients
        total_patients = conn.execute("SELECT COUNT(*) FROM patient").fetchone()[0]

        # 2. Priority Action Triage: Emergency, Urgent, Timely
        # We query active recommendations and bucket each patient uniquely by their highest active priority.
        cur = conn.execute(
            """
            SELECT patient_id, urgency
            FROM action_recommendation
            WHERE status IN ('pending', 'in_progress')
              AND urgency IN ('emergency', 'urgent', 'timely')
            """
        )
        patient_highest_urgency: Dict[int, str] = {}
        urgency_weight = {"emergency": 1, "urgent": 2, "timely": 3}

        for row in cur.fetchall():
            pid = row["patient_id"]
            u = row["urgency"].lower()
            if u not in urgency_weight:
                continue
            if pid not in patient_highest_urgency:
                patient_highest_urgency[pid] = u
            else:
                if urgency_weight[u] < urgency_weight[patient_highest_urgency[pid]]:
                    patient_highest_urgency[pid] = u

        emergency_count = sum(1 for u in patient_highest_urgency.values() if u == "emergency")
        urgent_count = sum(1 for u in patient_highest_urgency.values() if u == "urgent")
        timely_count = sum(1 for u in patient_highest_urgency.values() if u == "timely")
        require_attention_total = len(patient_highest_urgency)

        # 3. Active ASHA worker count
        asha_cur = conn.execute(
            """
            SELECT COUNT(DISTINCT assigned_asha_id)
            FROM patient
            WHERE assigned_asha_id IS NOT NULL AND TRIM(assigned_asha_id) != ''
            """
        )
        active_ashas = asha_cur.fetchone()[0]

        # 4. Assessment count for the selected reporting timeframe
        visit_clause = ""
        nutr_clause = ""
        immu_clause = ""
        params: List[Any] = []

        if start_date and end_date:
            visit_clause = "WHERE visit_date >= ? AND visit_date <= ?"
            nutr_clause = "WHERE assessment_date >= ? AND assessment_date <= ?"
            immu_clause = "WHERE (administration_date >= ? AND administration_date <= ?) OR (SUBSTR(recorded_at, 1, 10) >= ? AND SUBSTR(recorded_at, 1, 10) <= ?)"
            params = [start_date, end_date]

        v_count = conn.execute(f"SELECT COUNT(*) FROM visit {visit_clause}", tuple(params) if visit_clause else ()).fetchone()[0]
        n_count = conn.execute(f"SELECT COUNT(*) FROM nutrition_assessment {nutr_clause}", tuple(params) if nutr_clause else ()).fetchone()[0]
        i_params = [start_date, end_date, start_date, end_date] if start_date and end_date else ()
        i_count = conn.execute(f"SELECT COUNT(*) FROM immunization_record {immu_clause}", tuple(i_params) if immu_clause else ()).fetchone()[0]

        total_assessments = v_count + n_count + i_count

        reporting_meta = {
            "start_date": start_date or "all_time",
            "end_date": end_date or "all_time",
            "period": period or "all",
            "visits_count": v_count,
            "nutrition_count": n_count,
            "immunization_count": i_count,
        }

        return OverviewSummaryResponse(
            total_registered_patients=total_patients,
            patients_requiring_attention=require_attention_total,
            emergency_patient_count=emergency_count,
            urgent_patient_count=urgent_count,
            timely_patient_count=timely_count,
            active_asha_count=active_ashas,
            assessment_count=total_assessments,
            reporting_period=reporting_meta,
        )


# ── 2. Risk Snapshot Service ──────────────────────────────────────────────────

def get_risk_snapshot(db_path: Optional[Path] = None) -> RiskSnapshotResponse:
    """Generates independent population distributions across Physical, Contextual, and Mental Health domains."""
    if db_path is None:
        db_path = store.DB_PATH
    with store._connect(db_path) as conn:
        total_patients = conn.execute("SELECT COUNT(*) FROM patient").fetchone()[0]

        # A. Physical Risk Distribution (Latest valid patient-linked vitals)
        phys_rows = conn.execute(
            """
            WITH latest_vitals AS (
                SELECT v.patient_id, vt.systolic_bp, vt.diastolic_bp, vt.blood_sugar,
                       ROW_NUMBER() OVER (PARTITION BY v.patient_id ORDER BY v.visit_date DESC, v.visit_id DESC) as rn
                FROM visit v
                JOIN vitals vt ON vt.visit_id = v.visit_id
                WHERE vt.systolic_bp IS NOT NULL OR vt.blood_sugar IS NOT NULL
            )
            SELECT p.patient_id, lv.systolic_bp, lv.diastolic_bp, lv.blood_sugar
            FROM patient p
            LEFT JOIN latest_vitals lv ON lv.patient_id = p.patient_id AND lv.rn = 1
            """
        ).fetchall()

        phys_high = 0
        phys_low = 0
        phys_missing = 0

        for r in phys_rows:
            sbp = r["systolic_bp"]
            dbp = r["diastolic_bp"]
            bs = r["blood_sugar"]
            if sbp is None and bs is None:
                phys_missing += 1
            elif (sbp is not None and sbp >= 140) or (dbp is not None and dbp >= 90) or _is_high_blood_sugar(bs):
                phys_high += 1
            else:
                phys_low += 1

        phys_dist = DomainRiskDistribution(
            domain="physical_risk",
            categories={"high_risk": phys_high, "low_risk": phys_low, "missing": phys_missing},
            highest_risk_category="high_risk",
            highest_risk_count=phys_high,
            total_assessed=phys_high + phys_low,
            total_missing=phys_missing,
        )

        # B. Contextual Risk Distribution (Random Forest model)
        ctx_rows = conn.execute(
            """
            WITH latest_ctx AS (
                SELECT v.patient_id, c.risk_category,
                       ROW_NUMBER() OVER (PARTITION BY v.patient_id ORDER BY v.visit_date DESC, v.visit_id DESC) as rn
                FROM visit v
                JOIN contextual_risk_assessment c ON c.visit_id = v.visit_id
            )
            SELECT p.patient_id, lc.risk_category
            FROM patient p
            LEFT JOIN latest_ctx lc ON lc.patient_id = p.patient_id AND lc.rn = 1
            """
        ).fetchall()

        ctx_high = 0
        ctx_mod = 0
        ctx_low = 0
        ctx_missing = 0

        for r in ctx_rows:
            cat = (r["risk_category"] or "").strip().lower()
            if not cat:
                ctx_missing += 1
            elif cat in ("high", "elevated"):
                ctx_high += 1
            elif cat == "moderate":
                ctx_mod += 1
            elif cat == "low":
                ctx_low += 1
            else:
                ctx_missing += 1

        ctx_dist = DomainRiskDistribution(
            domain="contextual_risk",
            categories={"high": ctx_high, "moderate": ctx_mod, "low": ctx_low, "missing": ctx_missing},
            highest_risk_category="high",
            highest_risk_count=ctx_high,
            total_assessed=ctx_high + ctx_mod + ctx_low,
            total_missing=ctx_missing,
        )

        # C. Mental Health Screening (PHQ-9)
        mh_rows = conn.execute(
            """
            WITH latest_mh AS (
                SELECT v.patient_id, m.total_score, m.severity, m.urgent_safety_flag,
                       ROW_NUMBER() OVER (PARTITION BY v.patient_id ORDER BY v.visit_date DESC, v.visit_id DESC) as rn
                FROM visit v
                JOIN mental_health_assessment m ON m.visit_id = v.visit_id
            )
            SELECT p.patient_id, lm.total_score, lm.severity, lm.urgent_safety_flag
            FROM patient p
            LEFT JOIN latest_mh lm ON lm.patient_id = p.patient_id AND lm.rn = 1
            """
        ).fetchall()

        mh_counts = {
            "severe": 0,
            "moderately_severe": 0,
            "moderate": 0,
            "mild": 0,
            "minimal": 0,
            "missing": 0,
        }
        safety_flags = 0

        for r in mh_rows:
            sev = (r["severity"] or "").strip().lower()
            if not sev:
                mh_counts["missing"] += 1
            else:
                if "moderately_severe" in sev or "moderately severe" in sev:
                    mh_counts["moderately_severe"] += 1
                elif "severe" in sev:
                    mh_counts["severe"] += 1
                elif "moderate" in sev:
                    mh_counts["moderate"] += 1
                elif "mild" in sev:
                    mh_counts["mild"] += 1
                elif "minimal" in sev:
                    mh_counts["minimal"] += 1
                else:
                    mh_counts["missing"] += 1

                if r["urgent_safety_flag"] == 1:
                    safety_flags += 1

        total_assessed_mh = sum(v for k, v in mh_counts.items() if k != "missing")

        mh_dist = DomainRiskDistribution(
            domain="mental_health",
            categories=mh_counts,
            highest_risk_category="severe",
            highest_risk_count=mh_counts["severe"],
            total_assessed=total_assessed_mh,
            total_missing=mh_counts["missing"],
            safety_flags_count=safety_flags,
        )

        return RiskSnapshotResponse(
            total_registered_patients=total_patients,
            physical_risk=phys_dist,
            contextual_risk=ctx_dist,
            mental_health=mh_dist,
        )


# ── 3. Maternal Health Snapshot Service ───────────────────────────────────────

def get_health_snapshot(db_path: Optional[Path] = None) -> HealthSnapshotResponse:
    """Generates clinical indicators across Physical, Mental Health, Nutrition, and Immunization."""
    if db_path is None:
        db_path = store.DB_PATH
    with store._connect(db_path) as conn:
        total_patients = conn.execute("SELECT COUNT(*) FROM patient").fetchone()[0]

        # 1. Physical Health
        phys_rows = conn.execute(
            """
            WITH latest_vitals AS (
                SELECT v.patient_id, vt.systolic_bp, vt.diastolic_bp, vt.blood_sugar,
                       ROW_NUMBER() OVER (PARTITION BY v.patient_id ORDER BY v.visit_date DESC, v.visit_id DESC) as rn
                FROM visit v
                JOIN vitals vt ON vt.visit_id = v.visit_id
                WHERE vt.systolic_bp IS NOT NULL OR vt.blood_sugar IS NOT NULL
            )
            SELECT p.patient_id, lv.systolic_bp, lv.diastolic_bp, lv.blood_sugar
            FROM patient p
            LEFT JOIN latest_vitals lv ON lv.patient_id = p.patient_id AND lv.rn = 1
            """
        ).fetchall()

        phys_assessed = 0
        phys_missing = 0
        elevated_bp = 0
        elevated_bs = 0
        risk_dist = {"high_risk": 0, "low_risk": 0}

        for r in phys_rows:
            sbp = r["systolic_bp"]
            dbp = r["diastolic_bp"]
            bs = r["blood_sugar"]
            if sbp is None and bs is None:
                phys_missing += 1
            else:
                phys_assessed += 1
                is_high = False
                if sbp is not None and sbp >= 140:
                    elevated_bp += 1
                    is_high = True
                elif dbp is not None and dbp >= 90:
                    elevated_bp += 1
                    is_high = True
                if _is_high_blood_sugar(bs):
                    elevated_bs += 1
                    is_high = True

                if is_high:
                    risk_dist["high_risk"] += 1
                else:
                    risk_dist["low_risk"] += 1

        phys_snap = PhysicalHealthSnapshot(
            patients_with_vitals=phys_assessed,
            patients_missing_vitals=phys_missing,
            risk_distribution=risk_dist,
            elevated_bp_count=elevated_bp,
            elevated_blood_sugar_count=elevated_bs,
        )

        # 2. Mental Health
        mh_rows = conn.execute(
            """
            WITH latest_mh AS (
                SELECT v.patient_id, m.total_score, m.severity, m.urgent_safety_flag, m.at_risk,
                       ROW_NUMBER() OVER (PARTITION BY v.patient_id ORDER BY v.visit_date DESC, v.visit_id DESC) as rn
                FROM visit v
                JOIN mental_health_assessment m ON m.visit_id = v.visit_id
            )
            SELECT p.patient_id, lm.total_score, lm.severity, lm.urgent_safety_flag, lm.at_risk
            FROM patient p
            LEFT JOIN latest_mh lm ON lm.patient_id = p.patient_id AND lm.rn = 1
            """
        ).fetchall()

        mh_screened = 0
        mh_unscreened = 0
        sev_dist = {"minimal": 0, "mild": 0, "moderate": 0, "moderately_severe": 0, "severe": 0, "missing": 0}
        at_risk = 0
        safety_flags = 0

        for r in mh_rows:
            sev = (r["severity"] or "").strip().lower()
            if not sev:
                mh_unscreened += 1
                sev_dist["missing"] += 1
            else:
                mh_screened += 1
                if "moderately_severe" in sev or "moderately severe" in sev:
                    sev_dist["moderately_severe"] += 1
                elif "severe" in sev:
                    sev_dist["severe"] += 1
                elif "moderate" in sev:
                    sev_dist["moderate"] += 1
                elif "mild" in sev:
                    sev_dist["mild"] += 1
                elif "minimal" in sev:
                    sev_dist["minimal"] += 1

                score = r["total_score"] or 0
                if score >= 10 or r["at_risk"] == 1:
                    at_risk += 1

                if r["urgent_safety_flag"] == 1:
                    safety_flags += 1

        mh_snap = MentalHealthSnapshot(
            patients_screened=mh_screened,
            patients_unscreened=mh_unscreened,
            severity_distribution=sev_dist,
            at_risk_count=at_risk,
            safety_flags_count=safety_flags,
        )

        # 3. Nutrition Snapshot
        nutr_rows = conn.execute(
            """
            WITH latest_nutr AS (
                SELECT patient_id, gaps_json, assessment_date,
                       ROW_NUMBER() OVER (PARTITION BY patient_id ORDER BY assessment_date DESC, assessment_id DESC) as rn
                FROM nutrition_assessment
            )
            SELECT p.patient_id, ln.gaps_json
            FROM patient p
            LEFT JOIN latest_nutr ln ON ln.patient_id = p.patient_id AND ln.rn = 1
            """
        ).fetchall()

        nutr_assessed = 0
        nutr_unassessed = 0
        nutr_adequacy = {"adequate": 0, "moderate_deficits": 0, "severe_deficits": 0, "unassessed": 0}
        severe_gaps = 0

        for r in nutr_rows:
            raw_gaps = r["gaps_json"]
            if raw_gaps is None:
                nutr_unassessed += 1
                nutr_adequacy["unassessed"] += 1
            else:
                nutr_assessed += 1
                try:
                    gaps_list = json.loads(raw_gaps) if isinstance(raw_gaps, str) else []
                except Exception:
                    gaps_list = []

                gap_count = len(gaps_list) if isinstance(gaps_list, list) else 0
                if gap_count == 0:
                    nutr_adequacy["adequate"] += 1
                elif any(
                    isinstance(g, str) and ("severe deficiency in " in g.lower() or "moderate gap in " in g.lower())
                    for g in gaps_list
                ):
                    has_macro_severe = any(
                        isinstance(g, str)
                        and "severe deficiency in " in g.lower()
                        and ("energy" in g.lower() or "protein" in g.lower())
                        for g in gaps_list
                    )
                    severe_non_vitd = sum(
                        1
                        for g in gaps_list
                        if isinstance(g, str)
                        and "severe deficiency in " in g.lower()
                        and "vitamin d" not in g.lower()
                    )
                    has_non_vitd_gap = any(
                        isinstance(g, str)
                        and ("severe deficiency in " in g.lower() or "moderate gap in " in g.lower())
                        and "vitamin d" not in g.lower()
                        for g in gaps_list
                    )
                    if has_macro_severe or severe_non_vitd >= 3:
                        nutr_adequacy["severe_deficits"] += 1
                        severe_gaps += 1
                    elif has_non_vitd_gap:
                        nutr_adequacy["moderate_deficits"] += 1
                    else:
                        nutr_adequacy["adequate"] += 1
                elif gap_count <= 2:
                    nutr_adequacy["moderate_deficits"] += 1
                else:
                    nutr_adequacy["severe_deficits"] += 1
                    severe_gaps += 1

        nutr_snap = NutritionSnapshot(
            patients_assessed=nutr_assessed,
            patients_unassessed=nutr_unassessed,
            adequacy_summary=nutr_adequacy,
            severe_gaps_count=severe_gaps,
        )

        # 4. Immunization Snapshot (MoHFW UIP India Td schedule)
        immu_records = conn.execute(
            """
            SELECT patient_id, vaccine_name, dose_number, status, administration_date
            FROM immunization_record
            ORDER BY patient_id ASC, dose_number ASC
            """
        ).fetchall()

        patient_doses: Dict[int, Dict[str, Dict[str, Any]]] = {}
        for r in immu_records:
            pid = r["patient_id"]
            if pid not in patient_doses:
                patient_doses[pid] = {}
            v_name = (r["vaccine_name"] or "").strip()
            patient_doses[pid][v_name] = {
                "dose_number": r["dose_number"],
                "status": (r["status"] or "").lower(),
                "date": r["administration_date"],
            }

        td1 = {"administered": 0, "pending": 0, "overdue": 0}
        td2 = {"administered": 0, "pending": 0, "overdue": 0, "booster_eligible": 0}
        td_booster = {"administered": 0, "pending": 0, "overdue": 0, "not_applicable": 0}
        cohort = {"fully_immunized": 0, "partially_immunized": 0, "overdue": 0, "unassessed": 0}

        all_patient_ids = [p["patient_id"] for p in conn.execute("SELECT patient_id FROM patient").fetchall()]

        for pid in all_patient_ids:
            if pid not in patient_doses or not patient_doses[pid]:
                cohort["unassessed"] += 1
                td1["pending"] += 1
                td2["pending"] += 1
                td_booster["not_applicable"] += 1
                continue

            doses = patient_doses[pid]
            has_td1 = "Td-1" in doses and doses["Td-1"]["status"] == "completed"
            has_td2 = "Td-2" in doses and doses["Td-2"]["status"] == "completed"
            has_booster = "Td-Booster" in doses and doses["Td-Booster"]["status"] == "completed"

            is_overdue = any(d["status"] == "overdue" for d in doses.values())

            if has_td1:
                td1["administered"] += 1
            elif "Td-1" in doses and doses["Td-1"]["status"] == "overdue":
                td1["overdue"] += 1
            else:
                td1["pending"] += 1

            if has_td2:
                td2["administered"] += 1
            elif has_booster:
                td2["booster_eligible"] += 1
            elif "Td-2" in doses and doses["Td-2"]["status"] == "overdue":
                td2["overdue"] += 1
            else:
                td2["pending"] += 1

            if has_booster:
                td_booster["administered"] += 1
            elif "Td-Booster" in doses and doses["Td-Booster"]["status"] == "overdue":
                td_booster["overdue"] += 1
            else:
                td_booster["not_applicable"] += 1

            if has_td2 or has_booster:
                cohort["fully_immunized"] += 1
            elif is_overdue:
                cohort["overdue"] += 1
            elif has_td1:
                cohort["partially_immunized"] += 1
            else:
                cohort["unassessed"] += 1

        immu_snap = ImmunizationSnapshot(
            td1_status=td1,
            td2_status=td2,
            td_booster_status=td_booster,
            cohort_status=cohort,
        )

        return HealthSnapshotResponse(
            total_registered_patients=total_patients,
            physical_health=phys_snap,
            mental_health=mh_snap,
            nutrition=nutr_snap,
            immunization=immu_snap,
        )


# ── 4. Recent Trends Service ──────────────────────────────────────────────────

def _generate_period_intervals(
    period_type: str, limit: int, anchor_date: Optional[date] = None
) -> List[Tuple[str, date, date]]:
    """Generates consecutive chronological intervals (weekly or monthly)."""
    end_anchor = anchor_date or date.today()
    intervals = []

    if period_type == "weekly":
        # 7-day intervals ending at end_anchor
        curr_end = end_anchor
        for _ in range(limit):
            curr_start = curr_end - timedelta(days=6)
            year, week_num, _ = curr_start.isocalendar()
            label = f"{year}-W{week_num:02d}"
            intervals.append((label, curr_start, curr_end))
            curr_end = curr_start - timedelta(days=1)
        intervals.reverse()
    else:
        # Monthly intervals
        curr_y = end_anchor.year
        curr_m = end_anchor.month
        for _ in range(limit):
            # First day of current month
            m_start = date(curr_y, curr_m, 1)
            # Last day of current month
            if curr_m == 12:
                next_m = date(curr_y + 1, 1, 1)
            else:
                next_m = date(curr_y, curr_m + 1, 1)
            m_end = next_m - timedelta(days=1)
            label = f"{curr_y}-{curr_m:02d}"
            intervals.append((label, m_start, m_end))
            # Step back one month
            if curr_m == 1:
                curr_y -= 1
                curr_m = 12
            else:
                curr_m -= 1
        intervals.reverse()

    return intervals


def get_recent_trends(
    period: str = "weekly",
    limit: int = 8,
    start_date: Optional[str] = None,
    end_date: Optional[str] = None,
    db_path: Optional[Path] = None,
) -> TrendsResponse:
    """Computes periodic trends comparing total qualifying assessments against distinct flagged patients."""
    if db_path is None:
        db_path = store.DB_PATH
    p_type = "monthly" if period.lower() == "monthly" else "weekly"
    anchor = datetime.strptime(end_date, "%Y-%m-%d").date() if end_date else date.today()
    intervals = _generate_period_intervals(p_type, limit, anchor)

    buckets: List[TrendPeriodBucket] = []

    with store._connect(db_path) as conn:
        for label, b_start, b_end in intervals:
            s_str = b_start.isoformat()
            e_str = b_end.isoformat()

            # 1. Total qualifying assessment count in this period
            v_cnt = conn.execute(
                "SELECT COUNT(*) FROM visit WHERE visit_date >= ? AND visit_date <= ?",
                (s_str, e_str)
            ).fetchone()[0]
            n_cnt = conn.execute(
                "SELECT COUNT(*) FROM nutrition_assessment WHERE assessment_date >= ? AND assessment_date <= ?",
                (s_str, e_str)
            ).fetchone()[0]
            i_cnt = conn.execute(
                """
                SELECT COUNT(*) FROM immunization_record
                WHERE (administration_date >= ? AND administration_date <= ?)
                   OR (SUBSTR(recorded_at, 1, 10) >= ? AND SUBSTR(recorded_at, 1, 10) <= ?)
                """,
                (s_str, e_str, s_str, e_str)
            ).fetchone()[0]

            total_assessments = v_cnt + n_cnt + i_cnt

            # 2. Distinct flagged patients by domain
            # A. Physical risk flag
            phys_rows = conn.execute(
                """
                SELECT DISTINCT v.patient_id
                FROM visit v
                JOIN vitals vt ON vt.visit_id = v.visit_id
                WHERE v.visit_date >= ? AND v.visit_date <= ?
                  AND (
                      vt.systolic_bp >= 140
                      OR vt.diastolic_bp >= 90
                      OR (vt.blood_sugar > 30 AND vt.blood_sugar >= 140)
                      OR (vt.blood_sugar <= 30 AND vt.blood_sugar >= 7.8)
                  )
                """,
                (s_str, e_str)
            ).fetchall()
            phys_flagged_pids: Set[int] = {r["patient_id"] for r in phys_rows}

            # B. Contextual risk flag
            ctx_rows = conn.execute(
                """
                SELECT DISTINCT v.patient_id
                FROM visit v
                JOIN contextual_risk_assessment c ON c.visit_id = v.visit_id
                WHERE v.visit_date >= ? AND v.visit_date <= ?
                  AND LOWER(c.risk_category) IN ('high', 'elevated')
                """,
                (s_str, e_str)
            ).fetchall()
            ctx_flagged_pids: Set[int] = {r["patient_id"] for r in ctx_rows}

            # C. Mental health flag (Moderate/Severe or Item 9 safety flag)
            mh_rows = conn.execute(
                """
                SELECT DISTINCT v.patient_id
                FROM visit v
                JOIN mental_health_assessment m ON m.visit_id = v.visit_id
                WHERE v.visit_date >= ? AND v.visit_date <= ?
                  AND (m.total_score >= 10 OR m.urgent_safety_flag = 1 OR LOWER(m.severity) IN ('moderate', 'moderately_severe', 'severe'))
                """,
                (s_str, e_str)
            ).fetchall()
            mh_flagged_pids: Set[int] = {r["patient_id"] for r in mh_rows}

            # Total distinct flagged patients in this bucket (union of all domains)
            all_flagged = phys_flagged_pids | ctx_flagged_pids | mh_flagged_pids

            buckets.append(
                TrendPeriodBucket(
                    period_label=label,
                    start_date=s_str,
                    end_date=e_str,
                    qualifying_assessments_count=total_assessments,
                    distinct_patients_flagged=len(all_flagged),
                    domain_flags=TrendDomainFlags(
                        physical_flagged=len(phys_flagged_pids),
                        contextual_flagged=len(ctx_flagged_pids),
                        mental_health_flagged=len(mh_flagged_pids),
                    ),
                )
            )

    return TrendsResponse(period_type=p_type, buckets=buckets)


# ── 5. Priority Patients Service ──────────────────────────────────────────────

def get_priority_patients(
    limit: int = 5,
    status: str = "pending",
    db_path: Optional[Path] = None,
) -> PriorityPatientsResponse:
    """Returns top unique patients requiring immediate clinical attention, ranked by priority tier."""
    if db_path is None:
        db_path = store.DB_PATH
    status_filter = "AND ar.status IN ('pending', 'in_progress')" if status.lower() == "pending" else ""

    query = f"""
    SELECT ar.action_id, ar.patient_id, ar.visit_id, ar.domain, ar.trigger_observation,
           ar.action_text, ar.urgency, ar.created_at, ar.status,
           p.name, p.age, p.pregnancy_status, p.assigned_asha_id,
           v.visit_date
    FROM action_recommendation ar
    JOIN patient p ON p.patient_id = ar.patient_id
    LEFT JOIN visit v ON v.visit_id = ar.visit_id
    WHERE ar.urgency IN ('emergency', 'urgent', 'timely')
      {status_filter}
    ORDER BY CASE ar.urgency
        WHEN 'emergency' THEN 1
        WHEN 'urgent' THEN 2
        WHEN 'timely' THEN 3
        ELSE 4
    END ASC,
    COALESCE(v.visit_date, SUBSTR(ar.created_at, 1, 10)) DESC,
    ar.created_at DESC
    """

    with store._connect(db_path) as conn:
        rows = conn.execute(query).fetchall()

        # Deduplicate to ensure unique patients (each patient represented by their highest active priority)
        seen_pids: Set[int] = set()
        all_unique_patients: List[PriorityPatientItem] = []

        for r in rows:
            pid = r["patient_id"]
            if pid in seen_pids:
                continue
            seen_pids.add(pid)

            asha_id = r["assigned_asha_id"]
            asha_name = f"ASHA {asha_id}" if asha_id else "Unassigned"
            assessment_dt = r["visit_date"] or (r["created_at"][:10] if r["created_at"] else None)

            all_unique_patients.append(
                PriorityPatientItem(
                    patient_id=pid,
                    name=r["name"] or "Anonymous",
                    age=r["age"],
                    pregnancy_status=r["pregnancy_status"] or "pregnant",
                    priority_level=r["urgency"].lower(),
                    recommendation_title=r["trigger_observation"],
                    action_text=r["action_text"],
                    domain=r["domain"],
                    assessment_date=assessment_dt,
                    assigned_asha_id=asha_id,
                    asha_display_name=asha_name,
                    action_id=r["action_id"],
                    navigation_url=f"/patients/{pid}",
                )
            )

        return PriorityPatientsResponse(
            priority_patients=all_unique_patients[:limit] if limit > 0 else all_unique_patients,
            total_priority_count=len(seen_pids),
        )
