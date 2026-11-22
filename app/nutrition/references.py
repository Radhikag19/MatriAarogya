"""
references.py — ICMR-NIN (2020) Dietary Guidelines & Nutrient Reference Standards for Indian Pregnant Women.

Authoritative Source:
- Indian Council of Medical Research (ICMR) & National Institute of Nutrition (NIN)
- "Recommended Dietary Allowances and Estimated Average Requirements for Indians" (2020 Report)
- Applicable Population: Adult Indian Women during Pregnancy and Lactation.
"""
from typing import Dict, Any, List

REFERENCE_METADATA = {
    "source": "ICMR-NIN (Indian Council of Medical Research - National Institute of Nutrition)",
    "publication_year": 2020,
    "guideline_title": "Nutrient Requirements for Indians: Recommended Dietary Allowances (RDA) and Estimated Average Requirements (EAR)",
    "target_population": "Adult Indian Women (18-45 years) across Pregnancy Trimesters and Lactation",
    "country": "India",
    "version": "ICMR-NIN-2020-v1.0"
}

# Baseline Sedentary Adult Female (Non-pregnant non-lactating):
# Energy: 1660 kcal/d, Protein: 46.0 g/d, Calcium: 1000 mg/d, Iron: 15 mg/d

NUTRIENT_REFERENCES_BY_STAGE: Dict[str, Dict[str, Dict[str, Any]]] = {
    "Trimester 1": {
        "energy_kcal": {
            "reference_value": 1660.0,
            "unit": "kcal/day",
            "type": "EAR",
            "label": "Daily Energy",
            "clinical_note": "No additional energy requirement in 1st trimester beyond basal 1660 kcal/day."
        },
        "protein_g": {
            "reference_value": 46.5,
            "unit": "g/day",
            "type": "RDA",
            "label": "Protein",
            "clinical_note": "+0.5 g/day additional protein in 1st trimester."
        },
        "fat_g": {
            "reference_value": 30.0,
            "unit": "g/day",
            "type": "RDA",
            "label": "Visible Fat",
            "clinical_note": "30 g/day visible fat requirement."
        },
        "fibre_g": {
            "reference_value": 25.0,
            "unit": "g/day",
            "type": "AI",
            "label": "Dietary Fibre",
            "clinical_note": "Adequate intake for gastrointestinal motility."
        },
        "iron_mg": {
            "reference_value": 27.0,
            "unit": "mg/day",
            "type": "RDA",
            "label": "Iron",
            "clinical_note": "Increased requirement (27 mg/day). Universal daily IFA tablet indicated."
        },
        "folate_mcg": {
            "reference_value": 570.0,
            "unit": "mcg/day",
            "type": "RDA",
            "label": "Folate / Folic Acid",
            "clinical_note": "Critical in 1st trimester to prevent neural tube defects."
        },
        "calcium_mg": {
            "reference_value": 1000.0,
            "unit": "mg/day",
            "type": "RDA",
            "label": "Calcium",
            "clinical_note": "Fetal skeletal development baseline."
        },
        "vitamin_d_iu": {
            "reference_value": 600.0,
            "unit": "IU/day",
            "type": "RDA",
            "label": "Vitamin D",
            "clinical_note": "15 mcg (600 IU) daily."
        },
        "vitamin_b12_mcg": {
            "reference_value": 2.2,
            "unit": "mcg/day",
            "type": "RDA",
            "label": "Vitamin B12",
            "clinical_note": "Essential for neurological and red blood cell development."
        }
    },
    "Trimester 2": {
        "energy_kcal": {
            "reference_value": 2010.0,
            "unit": "kcal/day",
            "type": "EAR",
            "label": "Daily Energy",
            "clinical_note": "+350 kcal/day extra energy for maternal and fetal tissue expansion."
        },
        "protein_g": {
            "reference_value": 55.5,
            "unit": "g/day",
            "type": "RDA",
            "label": "Protein",
            "clinical_note": "+9.5 g/day additional protein for rapid fetal growth."
        },
        "fat_g": {
            "reference_value": 30.0,
            "unit": "g/day",
            "type": "RDA",
            "label": "Visible Fat",
            "clinical_note": "30 g/day visible fat requirement."
        },
        "fibre_g": {
            "reference_value": 25.0,
            "unit": "g/day",
            "type": "AI",
            "label": "Dietary Fibre",
            "clinical_note": "Prevent pregnancy-related constipation."
        },
        "iron_mg": {
            "reference_value": 27.0,
            "unit": "mg/day",
            "type": "RDA",
            "label": "Iron",
            "clinical_note": "27 mg/day requirement. Continue daily IFA tablet."
        },
        "folate_mcg": {
            "reference_value": 570.0,
            "unit": "mcg/day",
            "type": "RDA",
            "label": "Folate",
            "clinical_note": "570 mcg/day RDA throughout pregnancy."
        },
        "calcium_mg": {
            "reference_value": 1000.0,
            "unit": "mg/day",
            "type": "RDA",
            "label": "Calcium",
            "clinical_note": "1000 mg/day RDA. Daily calcium supplementation from week 14."
        },
        "vitamin_d_iu": {
            "reference_value": 600.0,
            "unit": "IU/day",
            "type": "RDA",
            "label": "Vitamin D",
            "clinical_note": "600 IU/day."
        },
        "vitamin_b12_mcg": {
            "reference_value": 2.2,
            "unit": "mcg/day",
            "type": "RDA",
            "label": "Vitamin B12",
            "clinical_note": "2.2 mcg/day."
        }
    },
    "Trimester 3": {
        "energy_kcal": {
            "reference_value": 2010.0,
            "unit": "kcal/day",
            "type": "EAR",
            "label": "Daily Energy",
            "clinical_note": "+350 kcal/day extra energy."
        },
        "protein_g": {
            "reference_value": 68.0,
            "unit": "g/day",
            "type": "RDA",
            "label": "Protein",
            "clinical_note": "+22.0 g/day additional protein for peak fetal weight gain."
        },
        "fat_g": {
            "reference_value": 30.0,
            "unit": "g/day",
            "type": "RDA",
            "label": "Visible Fat",
            "clinical_note": "30 g/day."
        },
        "fibre_g": {
            "reference_value": 25.0,
            "unit": "g/day",
            "type": "AI",
            "label": "Dietary Fibre",
            "clinical_note": "25 g/day."
        },
        "iron_mg": {
            "reference_value": 27.0,
            "unit": "mg/day",
            "type": "RDA",
            "label": "Iron",
            "clinical_note": "27 mg/day."
        },
        "folate_mcg": {
            "reference_value": 570.0,
            "unit": "mcg/day",
            "type": "RDA",
            "label": "Folate",
            "clinical_note": "570 mcg/day."
        },
        "calcium_mg": {
            "reference_value": 1000.0,
            "unit": "mg/day",
            "type": "RDA",
            "label": "Calcium",
            "clinical_note": "Peak fetal bone mineralization."
        },
        "vitamin_d_iu": {
            "reference_value": 600.0,
            "unit": "IU/day",
            "type": "RDA",
            "label": "Vitamin D",
            "clinical_note": "600 IU/day."
        },
        "vitamin_b12_mcg": {
            "reference_value": 2.2,
            "unit": "mcg/day",
            "type": "RDA",
            "label": "Vitamin B12",
            "clinical_note": "2.2 mcg/day."
        }
    },
    "Postpartum": {
        "energy_kcal": {
            "reference_value": 2260.0,
            "unit": "kcal/day",
            "type": "EAR",
            "label": "Daily Energy",
            "clinical_note": "+600 kcal/day for lactation support (0-6 months postpartum)."
        },
        "protein_g": {
            "reference_value": 63.0,
            "unit": "g/day",
            "type": "RDA",
            "label": "Protein",
            "clinical_note": "+17.0 g/day additional protein for breast milk production."
        },
        "fat_g": {
            "reference_value": 30.0,
            "unit": "g/day",
            "type": "RDA",
            "label": "Visible Fat",
            "clinical_note": "30 g/day."
        },
        "fibre_g": {
            "reference_value": 25.0,
            "unit": "g/day",
            "type": "AI",
            "label": "Dietary Fibre",
            "clinical_note": "25 g/day."
        },
        "iron_mg": {
            "reference_value": 15.0,
            "unit": "mg/day",
            "type": "RDA",
            "label": "Iron",
            "clinical_note": "15 mg/day (lactation period)."
        },
        "folate_mcg": {
            "reference_value": 330.0,
            "unit": "mcg/day",
            "type": "RDA",
            "label": "Folate",
            "clinical_note": "330 mcg/day."
        },
        "calcium_mg": {
            "reference_value": 1200.0,
            "unit": "mg/day",
            "type": "RDA",
            "label": "Calcium",
            "clinical_note": "Increased to 1200 mg/day for breast milk calcium secretion."
        },
        "vitamin_d_iu": {
            "reference_value": 600.0,
            "unit": "IU/day",
            "type": "RDA",
            "label": "Vitamin D",
            "clinical_note": "600 IU/day."
        },
        "vitamin_b12_mcg": {
            "reference_value": 3.2,
            "unit": "mcg/day",
            "type": "RDA",
            "label": "Vitamin B12",
            "clinical_note": "Increased to 3.2 mcg/day."
        }
    }
}

# Gestational Weight Gain Reference Guidelines (IOM/WHO adapted for South Asian women)
# Total recommended gestational weight gain by pre-pregnancy BMI category
WEIGHT_GAIN_GUIDELINES = {
    "underweight": {
        "pre_bmi_range": "< 18.5",
        "total_gain_min_kg": 12.5,
        "total_gain_max_kg": 18.0,
        "weekly_rate_kg": 0.51,
        "guidance": "Mother is underweight. Requires nutrient-dense diet and take-home Anganwadi ration (poshahar)."
    },
    "normal": {
        "pre_bmi_range": "18.5 - 24.9",
        "total_gain_min_kg": 11.5,
        "total_gain_max_kg": 16.0,
        "weekly_rate_kg": 0.42,
        "guidance": "Healthy pre-pregnancy weight. Maintain steady, balanced weekly weight gain."
    },
    "overweight": {
        "pre_bmi_range": "25.0 - 29.9",
        "total_gain_min_kg": 7.0,
        "total_gain_max_kg": 11.5,
        "weekly_rate_kg": 0.28,
        "guidance": "Overweight pre-pregnancy. Advise gentle daily physical activity and avoidance of fried/sugary foods."
    },
    "obese": {
        "pre_bmi_range": ">= 30.0",
        "total_gain_min_kg": 5.0,
        "total_gain_max_kg": 9.0,
        "weekly_rate_kg": 0.22,
        "guidance": "High weight. Monitor blood pressure and blood sugar closely at clinic."
    }
}

# Culturally Appropriate Indian Food Alternatives by Deficiency
CULTURAL_FOOD_SUGGESTIONS = {
    "protein": [
        "Include 2 katori thick dal or rajma/chole daily in meals.",
        "Add roasted chana (gram) and roasted peanuts (mungphali) for healthy snacks.",
        "Consume 1 glass of milk or 1 katori curd/chaas (buttermilk) every day.",
        "If non-vegetarian or eggetarian, include 1 boiled egg daily or well-cooked fish/poultry.",
        "Incorporate soybean granules or paneer into vegetables."
    ],
    "iron": [
        "Eat green leafy vegetables (palak, methi, sarson, bathua, drumstick/moringa leaves) 3-4 times a week.",
        "Take roasted chana with a small piece of jaggery (gur) after meals.",
        "Take 1 red Iron-Folic Acid (IFA) tablet daily with lemon water or plain water (never with tea or milk).",
        "Eat seasonal iron-rich fruits: amla, guava, pomegranate (anar), dates (khajoor)."
    ],
    "calcium": [
        "Drink 1-2 glasses of boiled milk, chaas, or eat curd daily.",
        "Incorporate ragi (finger millet / nachni) porridge, roti, or dosa in weekly diet.",
        "Sprinkle roasted sesame seeds (til) on food or eat til laddu.",
        "Take 1 Calcium-Vitamin D tablet daily, spaced at least 2 hours apart from the iron tablet."
    ],
    "energy": [
        "Ensure at least 3 wholesome meals and 2 nutritious snacks every day.",
        "Add 1 teaspoon of ghee or oil to meals for concentrated healthy energy.",
        "Enroll at the local Anganwadi centre for daily Take-Home Ration (THR / Poshahar).",
        "Eat wholesome khichdi enriched with vegetables, dal, and peanuts."
    ],
    "folate": [
        "Eat green leafy vegetables, beans, and oranges/citrus fruits regularly.",
        "Ensure daily IFA supplementation as prescribed by the ANM/doctor."
    ],
    "fibre": [
        "Use whole wheat flour with bran, whole dal with husk, and fresh vegetables to prevent constipation.",
        "Drink at least 8 to 10 glasses of clean, boiled or filtered water daily."
    ]
}


# ── Authoritative Indian Household Food Portion Values (ICMR-NIN IFCT 2017) ──
# Standard rural & community portion sizes for 24-hour dietary recall by ASHA workers.
INDIAN_FOOD_PORTIONS: Dict[str, Dict[str, Any]] = {
    "roti_count": {
        "name_en": "Roti / Chapati",
        "name_hi": "रोटी / चपाती",
        "measure": "1 medium wheat roti (~30g flour)",
        "nutrients": {
            "energy_kcal": 85.0,
            "carbohydrates_g": 17.5,
            "protein_g": 3.0,
            "fat_g": 0.5,
            "fibre_g": 2.5,
            "iron_mg": 1.2,
            "calcium_mg": 12.0,
            "folate_mcg": 15.0,
            "vitamin_d_iu": 0.0,
            "vitamin_b12_mcg": 0.0
        }
    },
    "rice_katori": {
        "name_en": "Cooked Rice (Chawal)",
        "name_hi": "पका हुआ चावल",
        "measure": "1 medium katori / bowl (~150g cooked)",
        "nutrients": {
            "energy_kcal": 170.0,
            "carbohydrates_g": 38.0,
            "protein_g": 3.2,
            "fat_g": 0.4,
            "fibre_g": 1.0,
            "iron_mg": 0.6,
            "calcium_mg": 10.0,
            "folate_mcg": 10.0,
            "vitamin_d_iu": 0.0,
            "vitamin_b12_mcg": 0.0
        }
    },
    "dal_katori": {
        "name_en": "Cooked Dal / Pulses",
        "name_hi": "दाल / सांभर / छोले",
        "measure": "1 medium katori (~150ml)",
        "nutrients": {
            "energy_kcal": 125.0,
            "carbohydrates_g": 16.5,
            "protein_g": 7.2,
            "fat_g": 2.5,
            "fibre_g": 4.2,
            "iron_mg": 2.2,
            "calcium_mg": 38.0,
            "folate_mcg": 45.0,
            "vitamin_d_iu": 0.0,
            "vitamin_b12_mcg": 0.0
        }
    },
    "sabzi_katori": {
        "name_en": "Cooked Vegetables (Sabzi)",
        "name_hi": "पकी हुई सब्ज़ी",
        "measure": "1 medium katori (~150g)",
        "nutrients": {
            "energy_kcal": 85.0,
            "carbohydrates_g": 10.5,
            "protein_g": 2.0,
            "fat_g": 3.5,
            "fibre_g": 3.0,
            "iron_mg": 1.1,
            "calcium_mg": 32.0,
            "folate_mcg": 25.0,
            "vitamin_d_iu": 0.0,
            "vitamin_b12_mcg": 0.0
        }
    },
    "green_leafy_katori": {
        "name_en": "Green Leafy Vegetables (Saag/Palak/Methi)",
        "name_hi": "हरी पत्तेदार सब्ज़ी (साग/पालक)",
        "measure": "1 katori cooked (~150g)",
        "nutrients": {
            "energy_kcal": 65.0,
            "carbohydrates_g": 6.0,
            "protein_g": 3.2,
            "fat_g": 2.5,
            "fibre_g": 3.8,
            "iron_mg": 4.2,
            "calcium_mg": 130.0,
            "folate_mcg": 85.0,
            "vitamin_d_iu": 0.0,
            "vitamin_b12_mcg": 0.0
        }
    },
    "milk_glasses": {
        "name_en": "Milk (Doodh)",
        "name_hi": "दूध",
        "measure": "1 glass (~200ml)",
        "nutrients": {
            "energy_kcal": 135.0,
            "carbohydrates_g": 9.8,
            "protein_g": 6.5,
            "fat_g": 6.2,
            "fibre_g": 0.0,
            "iron_mg": 0.1,
            "calcium_mg": 240.0,
            "folate_mcg": 10.0,
            "vitamin_d_iu": 25.0,
            "vitamin_b12_mcg": 0.8
        }
    },
    "curd_katori": {
        "name_en": "Curd / Chaas (Dahi)",
        "name_hi": "दही / छाछ / मट्ठा",
        "measure": "1 katori / glass (~150g)",
        "nutrients": {
            "energy_kcal": 100.0,
            "carbohydrates_g": 6.0,
            "protein_g": 5.2,
            "fat_g": 5.0,
            "fibre_g": 0.0,
            "iron_mg": 0.1,
            "calcium_mg": 190.0,
            "folate_mcg": 12.0,
            "vitamin_d_iu": 15.0,
            "vitamin_b12_mcg": 0.5
        }
    },
    "egg_count": {
        "name_en": "Egg (Anda)",
        "name_hi": "अंडा (उबला/पका)",
        "measure": "1 whole egg (~50g)",
        "nutrients": {
            "energy_kcal": 75.0,
            "carbohydrates_g": 0.6,
            "protein_g": 6.5,
            "fat_g": 5.1,
            "fibre_g": 0.0,
            "iron_mg": 1.0,
            "calcium_mg": 26.0,
            "folate_mcg": 24.0,
            "vitamin_d_iu": 42.0,
            "vitamin_b12_mcg": 0.6
        }
    },
    "meat_fish_servings": {
        "name_en": "Meat / Fish / Chicken",
        "name_hi": "मांस / मछली / चिकन",
        "measure": "1 small cooked serving (~100g)",
        "nutrients": {
            "energy_kcal": 165.0,
            "carbohydrates_g": 1.5,
            "protein_g": 18.5,
            "fat_g": 8.5,
            "fibre_g": 0.0,
            "iron_mg": 2.4,
            "calcium_mg": 22.0,
            "folate_mcg": 12.0,
            "vitamin_d_iu": 20.0,
            "vitamin_b12_mcg": 1.6
        }
    },
    "oil_ghee_spoons": {
        "name_en": "Cooking Oil / Ghee",
        "name_hi": "तेल / घी (पकाने में)",
        "measure": "1 teaspoon (~5g)",
        "nutrients": {
            "energy_kcal": 45.0,
            "carbohydrates_g": 0.0,
            "protein_g": 0.0,
            "fat_g": 5.0,
            "fibre_g": 0.0,
            "iron_mg": 0.0,
            "calcium_mg": 0.0,
            "folate_mcg": 0.0,
            "vitamin_d_iu": 0.0,
            "vitamin_b12_mcg": 0.0
        }
    },
    "fruits_count": {
        "name_en": "Fresh Seasonal Fruit",
        "name_hi": "ताज़ा फल (केला/अमरूद/सेब/संतरा)",
        "measure": "1 medium fruit / serving (~100g)",
        "nutrients": {
            "energy_kcal": 70.0,
            "carbohydrates_g": 16.5,
            "protein_g": 1.1,
            "fat_g": 0.2,
            "fibre_g": 2.6,
            "iron_mg": 0.5,
            "calcium_mg": 18.0,
            "folate_mcg": 22.0,
            "vitamin_d_iu": 0.0,
            "vitamin_b12_mcg": 0.0
        }
    }
}


def calculate_intake_from_portions(portions_dict: Dict[str, float]) -> Dict[str, float]:
    """
    Computes total macro and micronutrient intakes by multiplying reported
    household meal portions with authoritative ICMR-NIN IFCT portion data.
    """
    totals: Dict[str, float] = {
        "energy_kcal": 0.0,
        "protein_g": 0.0,
        "carbohydrates_g": 0.0,
        "fat_g": 0.0,
        "fibre_g": 0.0,
        "iron_mg": 0.0,
        "folate_mcg": 0.0,
        "calcium_mg": 0.0,
        "vitamin_d_iu": 0.0,
        "vitamin_b12_mcg": 0.0,
    }

    for portion_key, count in portions_dict.items():
        if not count or count <= 0:
            continue
        if portion_key in INDIAN_FOOD_PORTIONS:
            item_nutrients = INDIAN_FOOD_PORTIONS[portion_key]["nutrients"]
            for nutr_name, amount in item_nutrients.items():
                if nutr_name in totals:
                    totals[nutr_name] += round(amount * float(count), 2)

    return {k: round(v, 1) for k, v in totals.items()}
