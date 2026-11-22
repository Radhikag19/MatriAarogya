package com.example.sanraksha.front

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sanraksha.UserProfileManager
import com.example.sanraksha.UserRole
import com.example.sanraksha.ui.components.PrimaryPillButton
import com.example.sanraksha.ui.theme.MaternalCardShape
import com.example.sanraksha.ui.theme.MaternalChipShape
import com.example.sanraksha.ui.theme.MaternalColors

/**
 * Screen 1: Role Selection Screen (role_selection).
 * Re-architected to conform strictly to Google Stitch reference (media_...9ec67054.png).
 * English-only, zero emojis, role-aware theming.
 */
@Composable
fun RoleSelectionScreen(
    onRoleSelected: (UserRole) -> Unit
) {
    var selectedRole by remember { mutableStateOf(UserRole.ASHA_WORKER) }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaternalColors.SurfaceBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Stitch App Brand Mark
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaternalColors.AshaPrimaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "MatriAarogya Logo",
                tint = MaternalColors.AshaPrimary,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "MatriAarogya",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaternalColors.AshaPrimaryDark,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Maternal Health & Clinical Care Companion",
            style = MaterialTheme.typography.bodyMedium,
            color = MaternalColors.TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Role Card 1: ASHA Worker
        StitchRoleCard(
            badgeText = "Healthcare Worker",
            badgeContainerColor = MaternalColors.AshaPrimaryContainer,
            badgeTextColor = MaternalColors.AshaPrimaryDark,
            title = "ASHA Worker",
            bulletPoints = listOf(
                "Manage village roster & clinical vitals",
                "Maternal screening & high-risk triage"
            ),
            accentColor = MaternalColors.AshaPrimary,
            isSelected = selectedRole == UserRole.ASHA_WORKER,
            onSelect = { selectedRole = UserRole.ASHA_WORKER }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Role Card 2: Expectant Mother
        StitchRoleCard(
            badgeText = "Mother & Family",
            badgeContainerColor = MaternalColors.MotherPrimaryContainer,
            badgeTextColor = MaternalColors.MotherPrimaryDark,
            title = "Expectant Mother",
            bulletPoints = listOf(
                "Weekly baby growth & nutrition guides",
                "Vaccination calendar & daily care log"
            ),
            accentColor = MaternalColors.MotherPrimary,
            isSelected = selectedRole == UserRole.EXPECTANT_MOTHER,
            onSelect = { selectedRole = UserRole.EXPECTANT_MOTHER }
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Switch reassurance caption
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaternalColors.TextMuted,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "You can switch roles anytime from Settings",
                style = MaterialTheme.typography.bodySmall,
                color = MaternalColors.TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Primary Action Pill CTA
        val buttonText = if (selectedRole == UserRole.EXPECTANT_MOTHER) {
            "Continue as Expectant Mother ➔"
        } else {
            "Continue as ASHA Worker ➔"
        }
        val buttonColor = if (selectedRole == UserRole.EXPECTANT_MOTHER) {
            MaternalColors.MotherPrimary
        } else {
            MaternalColors.AshaPrimary
        }

        PrimaryPillButton(
            text = buttonText,
            onClick = {
                UserProfileManager.selectRole(selectedRole)
                onRoleSelected(selectedRole)
            },
            containerColor = buttonColor
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun StitchRoleCard(
    badgeText: String,
    badgeContainerColor: Color,
    badgeTextColor: Color,
    title: String,
    bulletPoints: List<String>,
    accentColor: Color,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Card(
        shape = MaternalCardShape,
        colors = CardDefaults.cardColors(containerColor = MaternalColors.CardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.dp),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) accentColor else MaternalColors.CardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Role Badge Pill
                Surface(
                    shape = MaternalChipShape,
                    color = badgeContainerColor,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeTextColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaternalColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Bullet points with check-circle vectors
                bulletPoints.forEach { point ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = point,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaternalColors.TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Selection Circle Indicator
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        color = if (isSelected) accentColor else MaternalColors.CardBorder,
                        shape = CircleShape
                    )
                    .background(if (isSelected) accentColor else Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
