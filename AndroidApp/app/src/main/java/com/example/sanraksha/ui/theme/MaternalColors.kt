package com.example.sanraksha.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * MatriAarogya Centralized Design System Colors.
 * Strictly adheres to the approved Modern & Clinical-Friendly visual specification.
 */
object MaternalColors {
    // ── Role: ASHA Healthcare Worker ─────────────────────────────────────────
    val AshaPrimary = Color(0xFF00695C)       // Deep Teal
    val AshaPrimaryContainer = Color(0xFFE0F2F1) // Soft Teal Container
    val AshaPrimaryDark = Color(0xFF004D40)   // Dark Teal

    // ── Role: Expectant Mother & Family ──────────────────────────────────────
    val MotherPrimary = Color(0xFFC2185B)     // Maternal Rose
    val MotherPrimaryContainer = Color(0xFFFCE4EC) // Soft Rose Container
    val MotherPrimaryDark = Color(0xFF880E4F) // Dark Rose

    // ── Shared Neutral Surfaces (Light Mode Only) ───────────────────────────
    val SurfaceBackground = Color(0xFFF8F9FA) // Clean Off-White Background
    val CardSurface = Color(0xFFFFFFFF)       // Elevated Card Surface
    val CardBorder = Color(0xFFE0E0E0)        // Subtle Card Outline Border
    val Divider = Color(0xFFEEEEEE)           // Subtle Separator
    val TextPrimary = Color(0xFF263238)       // High-Contrast Charcoal
    val TextSecondary = Color(0xFF546E7A)     // Medium Slate Secondary
    val TextMuted = Color(0xFF90A4AE)         // Low-Contrast Slate Caption

    // ── 5-Tier Clinical Urgency Hierarchy ────────────────────────────────────
    // Tier 1: Emergency (Suicide ideation, severe hypertensive crisis, convulsions)
    val StatusCritical = Color(0xFFC62828)
    val StatusCriticalContainer = Color(0xFFFFEBEE)
    val StatusCriticalBorder = Color(0xFFEF9A9A)

    // Tier 2: Urgent (Severe depression, HBsAg positive, severe anemia)
    val StatusUrgent = Color(0xFFE65100)
    val StatusUrgentContainer = Color(0xFFFFF3E0)
    val StatusUrgentBorder = Color(0xFFFFCC80)

    // Tier 3: Timely (Overdue Td, moderate food insecurity)
    val StatusTimely = Color(0xFF1976D2)
    val StatusTimelyContainer = Color(0xFFE3F2FD)
    val StatusTimelyBorder = Color(0xFF90CAF9)

    // Tier 4: Routine / Positive / Completed (Routine ANC, Td due, tasks done)
    val StatusRoutine = Color(0xFF2E7D32)
    val StatusRoutineContainer = Color(0xFFE8F5E9)
    val StatusRoutineBorder = Color(0xFFA5D6A7)

    // Tier 5: Informational (General counseling, lifestyle education)
    val StatusInfo = Color(0xFF546E7A)
    val StatusInfoContainer = Color(0xFFECEFF1)
    val StatusInfoBorder = Color(0xFFCFD8DC)
}
