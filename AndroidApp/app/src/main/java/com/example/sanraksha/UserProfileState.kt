package com.example.sanraksha

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * User Profile / Role in MatriAarogya:
 * - ASHA_WORKER: Frontline health worker managing community mothers, recording checkups,
 *   performing screenings, and executing prioritized home-visit action plans.
 * - EXPECTANT_MOTHER: Pregnant woman or new mother tracking her own health, baby's growth,
 *   daily 4-block diet, vaccination status, and personalized maternal guidance.
 */
enum class UserRole(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val roleBadgeEn: String,
    val roleBadgeHi: String,
    val subtitleEn: String,
    val subtitleHi: String,
    val iconEmoji: String,
    val primaryColorHex: Long,
    val containerColorHex: Long,
    val greetingEn: String,
    val greetingHi: String
) {
    ASHA_WORKER(
        id = "asha",
        titleEn = "ASHA Worker",
        titleHi = "ASHA Worker",
        roleBadgeEn = "Healthcare Worker",
        roleBadgeHi = "Healthcare Worker",
        subtitleEn = "Manage village roster & clinical vitals",
        subtitleHi = "Manage village roster & clinical vitals",
        iconEmoji = "",
        primaryColorHex = 0xFF00695C, // Deep Teal
        containerColorHex = 0xFFE0F2F1,
        greetingEn = "Welcome, ASHA Worker",
        greetingHi = "Welcome, ASHA Worker"
    ),
    EXPECTANT_MOTHER(
        id = "mother",
        titleEn = "Expectant Mother",
        titleHi = "Expectant Mother",
        roleBadgeEn = "Mother & Family",
        roleBadgeHi = "Mother & Family",
        subtitleEn = "Weekly baby growth & nutrition guides",
        subtitleHi = "Weekly baby growth & nutrition guides",
        iconEmoji = "",
        primaryColorHex = 0xFFC2185B, // Rose / Maternal Pink
        containerColorHex = 0xFFFCE4EC,
        greetingEn = "Welcome, Expectant Mother",
        greetingHi = "Welcome, Expectant Mother"
    )
}

object UserProfileManager {
    private val _currentRole = MutableStateFlow(UserRole.ASHA_WORKER)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    private val _hasSelectedRole = MutableStateFlow(false)
    val hasSelectedRole: StateFlow<Boolean> = _hasSelectedRole.asStateFlow()

    private val _selectedMotherId = MutableStateFlow<Long?>(null)
    val selectedMotherId: StateFlow<Long?> = _selectedMotherId.asStateFlow()

    fun selectRole(role: UserRole) {
        _currentRole.value = role
        _hasSelectedRole.value = true
    }

    fun selectMother(patientId: Long) {
        _selectedMotherId.value = patientId
    }

    fun switchRole() {
        _currentRole.value = if (_currentRole.value == UserRole.ASHA_WORKER) {
            UserRole.EXPECTANT_MOTHER
        } else {
            UserRole.ASHA_WORKER
        }
    }

    val isAsha: Boolean
        get() = _currentRole.value == UserRole.ASHA_WORKER

    val isMother: Boolean
        get() = _currentRole.value == UserRole.EXPECTANT_MOTHER

    fun getPregnancyWeeklyTip(week: Int): String {
        return when {
            week <= 12 -> "First Trimester • Focus on folic acid, hydration, adequate rest & your first ANC visit."
            week <= 27 -> "Second Trimester • Baby is actively moving and hearing sounds! Ensure iron, calcium & daily balanced nutrition."
            else -> "Third Trimester • Baby's vital organs are maturing. Monitor daily kicks, keep blood pressure checked & prepare birth bag."
        }
    }

    // ── Profile-Tailored Text Helpers (English Only) ─────────────────────────

    fun getHomeScreenTitle(): Pair<String, String> {
        return if (isAsha) {
            "Maternal Health Roster" to "Community Health Roster"
        } else {
            "My Pregnancy Journey" to "My Maternal Care Journey"
        }
    }

    fun getHomeScreenSubtitle(): String {
        return if (isAsha) {
            "Monitor enrolled mothers, conduct screenings & track high-risk pregnancies"
        } else {
            "Track your baby's growth, daily meals, vaccines & personalized doctor advice"
        }
    }

    fun getVitalsScreenTitle(): String {
        return if (isAsha) {
            "Record Vitals & Predict Clinical Risk"
        } else {
            "Check My Vitals & Health Score"
        }
    }

    fun getMentalHealthScreenTitle(): String {
        return if (isAsha) {
            "Maternal Mental Health Screen (PHQ-9)"
        } else {
            "My Emotional Well-Being & Mood Check"
        }
    }

    fun getMentalHealthPrompt(): String {
        return if (isAsha) {
            "Over the last 2 weeks, how often has the mother been bothered by any of the following problems?"
        } else {
            "Over the last 2 weeks, how often have you been bothered by any of the following problems?"
        }
    }

    fun getNutritionScreenTitle(): String {
        return if (isAsha) {
            "Maternal Diet & Nutrition (ICMR-NIN)"
        } else {
            "What I Ate Today & Diet Advice"
        }
    }

    fun getNutritionScreenSubtitle(): String {
        return if (isAsha) {
            "24-Hour Dietary Recall for Mother • ICMR-NIN 2020 RDA Standard"
        } else {
            "Daily Food Tracker • Compare Nutrients for You & Your Baby"
        }
    }

    fun getImmunizationScreenTitle(): String {
        return if (isAsha) {
            "Maternal Immunization Tracker (Td UIP)"
        } else {
            "My Vaccination Schedule (Td Protection)"
        }
    }

    fun getActionPlanScreenTitle(): String {
        return if (isAsha) {
            "Prioritized ASHA Action Checklist"
        } else {
            "My Daily Care Checklist & Healthy Habits"
        }
    }

    fun getComprehensiveSummaryTitle(): String {
        return if (isAsha) {
            "Comprehensive Maternal Health Dossier"
        } else {
            "My Complete Maternal Health Report"
        }
    }

    fun getProfileScreenTitle(name: String): String {
        return if (isAsha) {
            "Maternal Dossier • $name"
        } else {
            "My Health Journey • $name"
        }
    }

    fun getVitalsAdviceTitle(): String {
        return if (isAsha) {
            "Actionable Steps for ASHA Worker:"
        } else {
            "Healthy Guidance for You & Your Baby:"
        }
    }

    fun getVitalsAdviceButtonText(isShown: Boolean): String {
        return if (isAsha) {
            if (isShown) "Hide Actions" else "View Actions"
        } else {
            if (isShown) "Hide Advice" else "View Advice"
        }
    }

    fun getRecordVitalsButtonText(): String {
        return if (isAsha) {
            "Record Physical Vitals & Predict Risk"
        } else {
            "Check My Vitals & Health Score"
        }
    }

    fun getMentalHealthButtonText(): String {
        return if (isAsha) {
            "Maternal Mental Health Screen (PHQ-9)"
        } else {
            "Emotional Well-Being & Mood Check"
        }
    }

    fun getHistoryButtonText(): String {
        return if (isAsha) {
            "Longitudinal Trajectory & History"
        } else {
            "My Health History & Progress Trends"
        }
    }

    fun getNutritionButtonText(): String {
        return if (isAsha) {
            "Maternal Diet & Nutrition (ICMR-NIN)"
        } else {
            "My Daily Diet Tracker (4 Meals)"
        }
    }

    fun getImmunizationButtonText(): String {
        return if (isAsha) {
            "Maternal Immunization Tracker (Td UIP)"
        } else {
            "My Vaccine Schedule (Td Protection)"
        }
    }

    fun getActionPlanButtonText(): String {
        return if (isAsha) {
            "Prioritized ASHA Action Plan"
        } else {
            "My Daily Care Plan & Checklist"
        }
    }

    fun getDossierButtonText(): String {
        return if (isAsha) {
            "Comprehensive Health Dossier"
        } else {
            "My Complete Health Dossier"
        }
    }
}
