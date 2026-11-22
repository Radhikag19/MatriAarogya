"""
router.py — FastAPI router for Canonical Physical Health Assessments and SHAP Explainability.
"""
from fastapi import APIRouter, HTTPException, status, Response
from typing import Dict, Any, List

from .schemas import (
    CreatePhysicalAssessmentRequest,
    PhysicalAssessmentResponse,
    GenerateExplanationResponse,
)
from . import service

router = APIRouter(prefix="/physical-health", tags=["physical-health"])


@router.post("/assessments", response_model=PhysicalAssessmentResponse)
def create_physical_assessment(req: CreatePhysicalAssessmentRequest, response: Response):
    """
    Canonical ingestion endpoint for physical health assessments.
    Saves assessment idempotently using client_assessment_uuid.
    Preserves original TFLite prediction and probability without Keras re-inference.
    Returns 201 Created for new assessments, 200 OK for duplicate retries.
    """
    try:
        assessment, is_duplicate = service.ingest_physical_assessment(req)
        if is_duplicate:
            response.status_code = status.HTTP_200_OK
        else:
            response.status_code = status.HTTP_201_CREATED
        return assessment
    except ValueError as e:
        msg = str(e)
        if "Patient with ID" in msg and "does not exist" in msg:
            raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail=msg)
        if "Visit" in msg and ("does not exist" in msg or "does not belong" in msg):
            raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail=msg)
        raise HTTPException(status_code=status.HTTP_422_UNPROCESSABLE_ENTITY, detail=msg)
    except Exception as e:
        raise HTTPException(status_code=status.HTTP_500_INTERNAL_SERVER_ERROR, detail=f"Unexpected error ingesting physical assessment: {str(e)}")


@router.get("/assessments/{assessment_id}", response_model=PhysicalAssessmentResponse)
def get_physical_assessment(assessment_id: str):
    """
    Retrieves a saved physical assessment by its primary key ID,
    including original prediction, probability, source, timestamps and explanation status.
    """
    assessment = service.get_physical_assessment(assessment_id)
    if not assessment:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail=f"Physical assessment {assessment_id} not found.")
    return assessment


@router.get("/patients/{patient_id}/assessments", response_model=List[PhysicalAssessmentResponse])
def get_patient_physical_assessments(patient_id: int):
    """
    Retrieves all physical assessments for a patient in reverse-chronological order,
    including original predictions, probabilities, explanation status and persisted SHAP explanations.
    """
    try:
        return service.get_patient_physical_assessments(patient_id)
    except ValueError as e:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail=str(e))
    except Exception as e:
        raise HTTPException(status_code=status.HTTP_500_INTERNAL_SERVER_ERROR, detail=f"Error retrieving physical assessments: {str(e)}")


@router.post("/assessments/{assessment_id}/generate-explanation", response_model=GenerateExplanationResponse)
def generate_assessment_explanation(assessment_id: str):
    """
    Generates, validates and persists genuine SHAP explanation for a saved physical assessment.
    Reconciles additivity against stored TFLite probability (delta <= 0.05) with retry.
    Never overwrites the original prediction or probability.
    """
    try:
        res = service.generate_and_persist_explanation(assessment_id)
        return res
    except ValueError as e:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail=str(e))
    except Exception as e:
        raise HTTPException(status_code=status.HTTP_500_INTERNAL_SERVER_ERROR, detail=f"Error generating SHAP explanation: {str(e)}")


@router.get("/assessments/{assessment_id}/explanation")
def get_assessment_explanation(assessment_id: str):
    """
    Retrieves the persisted SHAP explanation for an assessment.
    """
    try:
        expl, expl_status = service.get_assessment_explanation(assessment_id)
        if expl_status == "NOT_REQUESTED":
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"SHAP explanation has not been requested yet for assessment {assessment_id}."
            )
        if expl_status == "FAILED":
            raise HTTPException(
                status_code=status.HTTP_409_CONFLICT,
                detail=f"SHAP explanation generation previously failed additivity validation for assessment {assessment_id}. Retry via POST /physical-health/assessments/{assessment_id}/generate-explanation."
            )
        if not expl:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"Persisted SHAP explanation not found for assessment {assessment_id}."
            )
        return {
            "assessment_id": assessment_id,
            "patient_id": expl["patient_id"],
            "status": "COMPLETED",
            "explanation": expl
        }
    except ValueError as e:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail=str(e))
