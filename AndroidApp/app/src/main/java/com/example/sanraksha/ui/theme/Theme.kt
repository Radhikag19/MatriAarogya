package com.example.sanraksha.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import com.example.sanraksha.UserProfileManager
import com.example.sanraksha.UserRole

/**
 * Generates the role-aware Material 3 color scheme.
 * Strictly light mode only, adhering to the approved clinical design direction.
 */
fun getMaternalColorScheme(role: UserRole) = when (role) {
    UserRole.ASHA_WORKER -> lightColorScheme(
        primary = MaternalColors.AshaPrimary,
        onPrimary = Color.White,
        primaryContainer = MaternalColors.AshaPrimaryContainer,
        onPrimaryContainer = MaternalColors.AshaPrimaryDark,
        secondary = MaternalColors.MotherPrimary,
        onSecondary = Color.White,
        secondaryContainer = MaternalColors.MotherPrimaryContainer,
        onSecondaryContainer = MaternalColors.MotherPrimaryDark,
        tertiary = MaternalColors.StatusUrgent,
        onTertiary = Color.White,
        tertiaryContainer = MaternalColors.StatusUrgentContainer,
        onTertiaryContainer = MaternalColors.StatusUrgent,
        background = MaternalColors.SurfaceBackground,
        onBackground = MaternalColors.TextPrimary,
        surface = MaternalColors.CardSurface,
        onSurface = MaternalColors.TextPrimary,
        surfaceVariant = MaternalColors.AshaPrimaryContainer,
        onSurfaceVariant = MaternalColors.AshaPrimaryDark,
        outline = MaternalColors.CardBorder,
        outlineVariant = MaternalColors.Divider,
        error = MaternalColors.StatusCritical,
        onError = Color.White,
        errorContainer = MaternalColors.StatusCriticalContainer,
        onErrorContainer = MaternalColors.StatusCritical
    )
    UserRole.EXPECTANT_MOTHER -> lightColorScheme(
        primary = MaternalColors.MotherPrimary,
        onPrimary = Color.White,
        primaryContainer = MaternalColors.MotherPrimaryContainer,
        onPrimaryContainer = MaternalColors.MotherPrimaryDark,
        secondary = MaternalColors.AshaPrimary,
        onSecondary = Color.White,
        secondaryContainer = MaternalColors.AshaPrimaryContainer,
        onSecondaryContainer = MaternalColors.AshaPrimaryDark,
        tertiary = MaternalColors.StatusUrgent,
        onTertiary = Color.White,
        tertiaryContainer = MaternalColors.StatusUrgentContainer,
        onTertiaryContainer = MaternalColors.StatusUrgent,
        background = MaternalColors.SurfaceBackground,
        onBackground = MaternalColors.TextPrimary,
        surface = MaternalColors.CardSurface,
        onSurface = MaternalColors.TextPrimary,
        surfaceVariant = MaternalColors.MotherPrimaryContainer,
        onSurfaceVariant = MaternalColors.MotherPrimaryDark,
        outline = MaternalColors.CardBorder,
        outlineVariant = MaternalColors.Divider,
        error = MaternalColors.StatusCritical,
        onError = Color.White,
        errorContainer = MaternalColors.StatusCriticalContainer,
        onErrorContainer = MaternalColors.StatusCritical
    )
}

/**
 * MatriAarogya Central Role-Aware Theme.
 * Automatically dynamically adjusts primary branding based on active user role:
 * - ASHA Worker -> Deep Maternal Teal (#00695C)
 * - Expectant Mother -> Maternal Rose (#C2185B)
 */
@Composable
fun MatriAarogyaTheme(
    role: UserRole? = null,
    content: @Composable () -> Unit
) {
    val currentRoleState by UserProfileManager.currentRole.collectAsState()
    val activeRole = role ?: currentRoleState
    val colorScheme = getMaternalColorScheme(activeRole)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = MaternalShapes,
        content = content
    )
}

/**
 * Backward compatibility alias for SanrakshaTheme.
 */
@Composable
fun SanrakshaTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MatriAarogyaTheme(content = content)
}
