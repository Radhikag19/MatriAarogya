"""
schedule.py — National Immunization Schedule & Additional Maternal Recommendations.

Authoritative Sources:
- Ministry of Health & Family Welfare (MoHFW), Government of India (UIP Maternal Guidelines)
- WHO Guidelines for Maternal Pertussis (Tdap) and Seasonal Inactivated Influenza
- NVHCP (National Viral Hepatitis Control Program) Maternal HBsAg Guidelines
"""
from typing import Dict, Any, List

SCHEDULE_METADATA = {
    "source": "Ministry of Health and Family Welfare (MoHFW), Government of India & WHO Guidelines",
    "program": "Universal Immunization Programme (UIP) & Extended Maternal Care",
    "guideline_title": "National Immunization Schedule for Pregnant Women & Additional Maternal Prophylaxis",
    "country": "India",
    "version": "MoHFW-UIP-Expanded-v3.0"
}

VACCINE_DEFINITIONS: Dict[str, Dict[str, Any]] = {
    "Td-1": {
        "code": "Td-1",
        "full_name": "Tetanus and adult Diphtheria Toxoid Vaccine — Dose 1",
        "display_name": "Tetanus & adult Diphtheria (Td-1)",
        "category": "uip_maternal",
        "recipient_type": "MATERNAL",
        "is_uip": True,
        "recommendation_source": "Universal Immunization Programme (UIP), MoHFW India",
        "target_condition": "Maternal and Neonatal Tetanus (MNT) & Diphtheria",
        "recommended_timing": "Early in pregnancy / 1st Trimester (Weeks 1 to 16)",
        "minimum_interval_days": None,
        "dose_number": 1,
        "is_primary": True,
        "requires_clinician_review": False,
        "required_record_fields": ["administration_date", "confirmation_source", "card_verified"],
    },
    "Td-2": {
        "code": "Td-2",
        "full_name": "Tetanus and adult Diphtheria Toxoid Vaccine — Dose 2",
        "display_name": "Tetanus & adult Diphtheria (Td-2)",
        "category": "uip_maternal",
        "recipient_type": "MATERNAL",
        "is_uip": True,
        "recommendation_source": "Universal Immunization Programme (UIP), MoHFW India",
        "target_condition": "Maternal and Neonatal Tetanus (MNT) & Diphtheria",
        "recommended_timing": "4 weeks (28 days) after Td-1",
        "minimum_interval_days": 28,
        "dose_number": 2,
        "is_primary": True,
        "requires_clinician_review": False,
        "required_record_fields": ["administration_date", "confirmation_source", "card_verified"],
    },
    "Td-Booster": {
        "code": "Td-Booster",
        "full_name": "Tetanus and adult Diphtheria Toxoid Vaccine — Booster",
        "display_name": "Tetanus & adult Diphtheria (Td-Booster)",
        "category": "uip_maternal",
        "recipient_type": "MATERNAL",
        "is_uip": True,
        "recommendation_source": "Universal Immunization Programme (UIP), MoHFW India",
        "target_condition": "Maternal and Neonatal Tetanus (MNT) & Diphtheria",
        "recommended_timing": "If 2 doses received in prior pregnancy within last 3 years",
        "minimum_interval_days": None,
        "dose_number": 1,
        "is_primary": False,
        "requires_clinician_review": False,
        "required_record_fields": ["administration_date", "confirmation_source", "card_verified"],
    },
    "Tdap": {
        "code": "Tdap",
        "full_name": "Tetanus, Reduced Diphtheria and Acellular Pertussis Vaccine (Tdap)",
        "display_name": "Tetanus, Diphtheria & Acellular Pertussis (Tdap)",
        "category": "additional_maternal",
        "recipient_type": "MATERNAL",
        "is_uip": False,
        "recommendation_source": "WHO & Global Maternal Immunization Guidelines (Additional Recommendation)",
        "target_condition": "Maternal Pertussis (Whooping Cough) & Neonatal Passive Antibody Transfer",
        "recommended_timing": "27 weeks 0 days through 36 weeks 6 days of gestation",
        "gestational_window_start_weeks": 27,
        "gestational_window_end_weeks": 36,  # 36w6d
        "due_soon_threshold_weeks": 2,  # Flag 'due_soon' within 2 weeks of window (weeks 25-26)
        "minimum_interval_days": None,
        "dose_number": 1,
        "is_primary": False,
        "requires_clinician_review": True,
        "required_record_fields": ["administration_date", "confirmation_source", "card_verified"],
        "policy_note": (
            "Additional maternal recommendation for passive neonatal pertussis antibody transfer. "
            "Not a routine Indian UIP vaccine. If the optimal window (27-36w) has passed, clinician review is indicated."
        )
    },
    "Influenza": {
        "code": "Influenza",
        "full_name": "Seasonal Inactivated Influenza Vaccine (Injectable)",
        "display_name": "Inactivated Influenza Vaccine (Seasonal)",
        "category": "additional_maternal",
        "recipient_type": "MATERNAL",
        "is_uip": False,
        "recommendation_source": "WHO Maternal Influenza Guidance (Additional Seasonal Recommendation)",
        "target_condition": "Seasonal Influenza in Pregnant Women",
        "recommended_timing": "Any gestational stage during local seasonal influenza circulation",
        "vaccine_type": "inactivated",  # Live attenuated is contraindicated in pregnancy
        "seasonal": True,
        "current_season_default": "2024-2025",
        "minimum_interval_days": None,
        "dose_number": 1,
        "is_primary": False,
        "requires_clinician_review": True,
        "required_record_fields": ["administration_date", "confirmation_source", "season_label"],
        "policy_note": (
            "Seasonal inactivated influenza vaccine. Live attenuated intranasal vaccine is contraindicated. "
            "Additional recommendation requiring local confirmation of seasonal circulation and clinician consultation."
        )
    }
}

SCREENING_DEFINITIONS: Dict[str, Dict[str, Any]] = {
    "HBsAg": {
        "code": "HBsAg",
        "full_name": "Maternal Hepatitis B Surface Antigen (HBsAg) Screening",
        "display_name": "Hepatitis B (HBsAg) Blood Screening",
        "category": "maternal_screening",
        "recipient_type": "MATERNAL",
        "target_condition": "Perinatal Hepatitis B Virus (HBV) Transmission",
        "recommended_timing": "Early in antenatal care (1st ANC visit)",
        "recommendation_source": "National Viral Hepatitis Control Program (NVHCP), MoHFW India",
        "requires_followup_if_positive": True,
        "required_record_fields": ["screening_date", "screening_status", "screening_result", "verification_source"],
        "policy_note": (
            "Routine antenatal blood screening for HBsAg. If positive, mandatory specialist referral and delivery "
            "at an institution equipped with newborn Hepatitis B vaccine and Hepatitis B Immune Globulin (HBIG)."
        )
    },
    "tetanus_review": {
        "code": "tetanus_review",
        "full_name": "Maternal Tetanus Protection History & Clinical Review",
        "display_name": "Tetanus Protection Review",
        "category": "clinical_review",
        "recipient_type": "MATERNAL",
        "target_condition": "Tetanus Protection Verification & Exposure Assessment",
        "recommendation_source": "National Immunization Schedule Clinical Practice",
        "policy_note": (
            "Reviews documented UIP Td doses, verification status on physical MCP card, and flags any clinical concerns "
            "or need for clinician review without duplicating vaccine administration records."
        )
    }
}
