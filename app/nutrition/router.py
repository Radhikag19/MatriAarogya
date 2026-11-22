"""
router.py — FastAPI router for Maternal Nutrition Assessment.
"""
import json
from fastapi import APIRouter, HTTPException, Query
from typing import List, Dict, Any, Optional

from .schemas import (
    CreateNutritionAssessmentRequest,
    NutritionEvaluationResponse,
    NutrientIntakeInput,
    MealPortionsInput,
    PortionCalculationResponse,
    DietTextInput,
    MealBlocksInput,
)
from .freeform_parser import parse_freeform_diet_text, parse_meal_blocks, DietTextParseResult
from .service import evaluate_nutrition_assessment
from .references import (
    REFERENCE_METADATA,
    NUTRIENT_REFERENCES_BY_STAGE,
    WEIGHT_GAIN_GUIDELINES,
    INDIAN_FOOD_PORTIONS,
    calculate_intake_from_portions,
)
from app.mental_health import store

router = APIRouter(prefix="/nutrition", tags=["nutrition"])


@router.post("/calculate-portions", response_model=PortionCalculationResponse)
def calculate_nutrients_from_portions(portions: MealPortionsInput):
    """
    Accepts everyday rural Indian household food portion counts (rotis, katoris of rice/dal/sabzi,
    glasses of milk, eggs, etc.) and calculates estimated macro & micronutrient totals using
    ICMR-NIN Indian Food Composition Tables (IFCT 2017).
    """
    totals = calculate_intake_from_portions(portions.model_dump())
    intake_obj = NutrientIntakeInput(**totals)

    summary_items = []
    portions_dict = portions.model_dump()
    for key, count in portions_dict.items():
        if count > 0 and key in INDIAN_FOOD_PORTIONS:
            item = INDIAN_FOOD_PORTIONS[key]
            name = item["name_en"]
            hi = item["name_hi"]
            summary_items.append(f"{count:g}x {name} ({hi})")

    return PortionCalculationResponse(
        meal_portions=portions,
        calculated_intake=intake_obj,
        food_summary=summary_items
    )


calculate_portions = calculate_nutrients_from_portions


@router.post("/parse-diet-text", response_model=DietTextParseResult)
def parse_diet_text_endpoint(req: DietTextInput):
    """
    Parses a freeform natural language text description or separate meal blocks (breakfast, lunch, dinner, others)
    of a mother's 24-hour food intake, identifying dishes, household portions, and computing ICMR-NIN nutrient totals.
    """
    if req.meal_blocks is not None:
        return parse_meal_blocks(
            breakfast=req.meal_blocks.breakfast,
            lunch=req.meal_blocks.lunch,
            dinner=req.meal_blocks.dinner,
            others=req.meal_blocks.others
        )
    return parse_freeform_diet_text(req.diet_text or "")


@router.get("/portion-standards")
def get_portion_standards():
    """
    Returns standard household portion definitions, names in English and Hindi, and nutrient values.
    """
    return {
        "portions": INDIAN_FOOD_PORTIONS,
        "source": "ICMR-NIN Indian Food Composition Tables (IFCT 2017)",
        "intended_use": "ASHA frontline 24-hour dietary intake recall"
    }


@router.post("/assessments", response_model=NutritionEvaluationResponse)
def submit_nutrition_assessment(req: CreateNutritionAssessmentRequest):
    patient = store.get_patient(req.patient_id)
    if not patient:
        raise HTTPException(status_code=404, detail=f"Patient ID {req.patient_id} not found")
    try:
        return evaluate_nutrition_assessment(req, persist=True)
    except Exception as e:
        raise HTTPException(status_code=422, detail=f"Error processing nutrition assessment: {str(e)}")


@router.get("/patients/{patient_id}/assessments")
def get_patient_nutrition_history(patient_id: int):
    patient = store.get_patient(patient_id)
    if not patient:
        raise HTTPException(status_code=404, detail=f"Patient ID {patient_id} not found")
    history = store.get_nutrition_assessments(patient_id)
    return {
        "patient_id": patient_id,
        "total_assessments": len(history),
        "assessments": history
    }


@router.get("/patients/{patient_id}/latest", response_model=NutritionEvaluationResponse)
def get_latest_patient_nutrition(patient_id: int):
    patient = store.get_patient(patient_id)
    if not patient:
        raise HTTPException(status_code=404, detail=f"Patient ID {patient_id} not found")
    latest = store.get_latest_nutrition_assessment(patient_id)
    if not latest:
        raise HTTPException(status_code=404, detail=f"No nutrition assessments found for patient {patient_id}")
    
    # Check if notes contained meal blocks, freeform text or portion breakdown
    meal_blocks_obj = None
    meal_portions_obj = None
    diet_text_val = None
    notes_val = latest.get("notes") or ""
    clean_notes = notes_val
    if "[MEAL_BLOCKS:" in notes_val:
        try:
            m_start = notes_val.find("[MEAL_BLOCKS:") + len("[MEAL_BLOCKS:")
            m_end = notes_val.find("]", m_start)
            if m_end != -1:
                m_json = json.loads(notes_val[m_start:m_end])
                meal_blocks_obj = MealBlocksInput(**m_json)
                clean_notes = (notes_val[:notes_val.find("[MEAL_BLOCKS:")] + notes_val[m_end + 1:]).strip()
        except Exception:
            pass
    if "[DIET_TEXT:" in clean_notes:
        try:
            d_start = clean_notes.find("[DIET_TEXT:") + len("[DIET_TEXT:")
            d_end = clean_notes.find("]", d_start)
            if d_end != -1:
                diet_text_val = clean_notes[d_start:d_end]
                clean_notes = (clean_notes[:clean_notes.find("[DIET_TEXT:")] + clean_notes[d_end + 1:]).strip()
        except Exception:
            pass
    if "[PORTIONS:" in clean_notes:
        try:
            p_start = clean_notes.find("[PORTIONS:") + len("[PORTIONS:")
            p_end = clean_notes.find("]", p_start)
            if p_end != -1:
                p_json = json.loads(clean_notes[p_start:p_end])
                meal_portions_obj = MealPortionsInput(**p_json)
                clean_notes = (clean_notes[:clean_notes.find("[PORTIONS:")] + clean_notes[p_end + 1:]).strip()
        except Exception:
            pass

    req_obj = CreateNutritionAssessmentRequest(
        patient_id=patient_id,
        visit_id=latest.get("visit_id"),
        assessment_date=latest.get("assessment_date"),
        gestational_age=latest.get("gestational_age"),
        trimester=latest.get("trimester"),
        height_cm=latest.get("height_cm"),
        current_weight_kg=latest.get("current_weight_kg"),
        pre_pregnancy_weight_kg=latest.get("pre_pregnancy_weight_kg"),
        meal_blocks=meal_blocks_obj,
        diet_text=diet_text_val,
        intake=NutrientIntakeInput(
            energy_kcal=latest.get("energy_kcal"),
            protein_g=latest.get("protein_g"),
            carbohydrates_g=latest.get("carbohydrates_g"),
            fat_g=latest.get("fat_g"),
            fibre_g=latest.get("fibre_g"),
            iron_mg=latest.get("iron_mg"),
            folate_mcg=latest.get("folate_mcg"),
            calcium_mg=latest.get("calcium_mg"),
            vitamin_d_iu=latest.get("vitamin_d_iu"),
            vitamin_b12_mcg=latest.get("vitamin_b12_mcg"),
        ),
        meal_portions=meal_portions_obj,
        dietary_pattern=latest.get("dietary_pattern", "vegetarian"),
        food_restrictions=latest.get("food_restrictions"),
        appetite_difficulty=latest.get("appetite_difficulty", "normal"),
        food_insecurity=bool(latest.get("food_insecurity")),
        supplements_taken=latest.get("supplements_taken", []),
        assessment_completeness=latest.get("assessment_completeness", "partial"),
        notes=clean_notes,
    )
    eval_resp = evaluate_nutrition_assessment(req_obj, persist=False)
    eval_resp.assessment_id = latest.get("assessment_id")
    eval_resp.meal_portions = meal_portions_obj
    return eval_resp


@router.get("/references")
def get_nutrition_reference_standards():
    return {
        "metadata": REFERENCE_METADATA,
        "nutrients_by_stage": NUTRIENT_REFERENCES_BY_STAGE,
        "gestational_weight_gain": WEIGHT_GAIN_GUIDELINES
    }
