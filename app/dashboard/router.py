"""
router.py — FastAPI router for Medical Officer PHC Overview aggregation endpoints.
"""
from typing import Optional
from fastapi import APIRouter, Query

from .schemas import (
    OverviewSummaryResponse,
    RiskSnapshotResponse,
    HealthSnapshotResponse,
    TrendsResponse,
    PriorityPatientsResponse,
)
from .service import (
    get_overview_summary,
    get_risk_snapshot,
    get_health_snapshot,
    get_recent_trends,
    get_priority_patients,
)

router = APIRouter(prefix="/dashboard/overview", tags=["dashboard-overview"])


@router.get("/summary", response_model=OverviewSummaryResponse)
def overview_summary(
    start_date: Optional[str] = Query(None, description="Filter start date (YYYY-MM-DD)"),
    end_date: Optional[str] = Query(None, description="Filter end date (YYYY-MM-DD)"),
    period: Optional[str] = Query(None, description="Reporting period metadata ('weekly', 'monthly', 'all')"),
):
    """Returns high-level PHC Overview KPI metrics including patient totals, triage counts, and assessment volume."""
    return get_overview_summary(start_date=start_date, end_date=end_date, period=period)


@router.get("/risk-snapshot", response_model=RiskSnapshotResponse)
def risk_snapshot():
    """Returns separate, uncombined population risk distributions across Physical, Contextual, and Mental Health domains."""
    return get_risk_snapshot()


@router.get("/health-snapshot", response_model=HealthSnapshotResponse)
def health_snapshot():
    """Returns multi-domain clinical summary indicators across Physical Health, Mental Health, Nutrition, and Immunization."""
    return get_health_snapshot()


@router.get("/trends", response_model=TrendsResponse)
def recent_trends(
    period: str = Query("weekly", description="Aggregation bucket interval: 'weekly' or 'monthly'"),
    limit: int = Query(8, ge=1, le=52, description="Number of historical periods to retrieve"),
    start_date: Optional[str] = Query(None, description="Optional start boundary date (YYYY-MM-DD)"),
    end_date: Optional[str] = Query(None, description="Optional end boundary date (YYYY-MM-DD)"),
):
    """Returns periodic trends contrasting qualifying assessment volume against distinct flagged patients by domain."""
    return get_recent_trends(period=period, limit=limit, start_date=start_date, end_date=end_date)


@router.get("/priority-patients", response_model=PriorityPatientsResponse)
def priority_patients(
    limit: int = Query(5, ge=1, le=500, description="Maximum number of unique priority patients to return"),
    status: str = Query("pending", description="Action recommendation status ('pending' or 'all')"),
):
    """Returns the top unique patients requiring immediate clinical attention, ranked strictly by priority tier."""
    return get_priority_patients(limit=limit, status=status)
