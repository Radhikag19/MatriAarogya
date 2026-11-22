package com.example.sanraksha.front

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sanraksha.UserProfileManager
import com.example.sanraksha.UserRole
import com.example.sanraksha.ui.theme.MaternalCardShape
import com.example.sanraksha.ui.theme.MaternalChipShape
import com.example.sanraksha.ui.theme.MaternalColors
import com.example.sanraksha.ui.theme.MaternalPillShape

/**
 * Reusable pill badge to display in the TopAppBar of screens.
 * Shows active profile and allows 1-tap switching. English only, zero emojis.
 */
@Composable
fun ProfileBadgePill(
    modifier: Modifier = Modifier
) {
    val currentRole by UserProfileManager.currentRole.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    Surface(
        shape = MaternalPillShape,
        color = if (currentRole == UserRole.ASHA_WORKER) MaternalColors.AshaPrimaryContainer else MaternalColors.MotherPrimaryContainer,
        border = BorderStroke(
            1.dp,
            if (currentRole == UserRole.ASHA_WORKER) MaternalColors.AshaPrimary.copy(alpha = 0.5f) else MaternalColors.MotherPrimary.copy(alpha = 0.5f)
        ),
        modifier = modifier.clickable { showDialog = true }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (currentRole == UserRole.ASHA_WORKER) Icons.Default.Person else Icons.Default.Face,
                contentDescription = null,
                tint = if (currentRole == UserRole.ASHA_WORKER) MaternalColors.AshaPrimary else MaternalColors.MotherPrimary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = currentRole.titleEn,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (currentRole == UserRole.ASHA_WORKER) MaternalColors.AshaPrimary else MaternalColors.MotherPrimary
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "▾",
                fontSize = 11.sp,
                color = if (currentRole == UserRole.ASHA_WORKER) MaternalColors.AshaPrimary else MaternalColors.MotherPrimary
            )
        }
    }

    if (showDialog) {
        ProfileSwitchDialog(
            currentRole = currentRole,
            onDismiss = { showDialog = false },
            onSelectRole = { role ->
                UserProfileManager.selectRole(role)
                showDialog = false
            }
        )
    }
}

/**
 * Clean English-only profile switch dialog using Material Vector Icons.
 */
@Composable
fun ProfileSwitchDialog(
    currentRole: UserRole,
    onDismiss: () -> Unit,
    onSelectRole: (UserRole) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Switch User Profile",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaternalColors.TextPrimary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Both profiles have full access to maternal features with role-tailored guidance:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaternalColors.TextSecondary
                )

                // Option 1: ASHA Worker
                Card(
                    shape = MaternalCardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = if (currentRole == UserRole.ASHA_WORKER) MaternalColors.AshaPrimaryContainer else MaternalColors.CardSurface
                    ),
                    border = BorderStroke(
                        width = if (currentRole == UserRole.ASHA_WORKER) 2.dp else 1.dp,
                        color = if (currentRole == UserRole.ASHA_WORKER) MaternalColors.AshaPrimary else MaternalColors.CardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectRole(UserRole.ASHA_WORKER) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaternalColors.AshaPrimaryContainer,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = MaternalColors.AshaPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ASHA Worker",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaternalColors.AshaPrimaryDark
                            )
                            Text(
                                text = "Community health worker mode & home visits",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaternalColors.TextSecondary
                            )
                        }

                        if (currentRole == UserRole.ASHA_WORKER) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Active",
                                tint = MaternalColors.AshaPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Option 2: Expectant Mother
                Card(
                    shape = MaternalCardShape,
                    colors = CardDefaults.cardColors(
                        containerColor = if (currentRole == UserRole.EXPECTANT_MOTHER) MaternalColors.MotherPrimaryContainer else MaternalColors.CardSurface
                    ),
                    border = BorderStroke(
                        width = if (currentRole == UserRole.EXPECTANT_MOTHER) 2.dp else 1.dp,
                        color = if (currentRole == UserRole.EXPECTANT_MOTHER) MaternalColors.MotherPrimary else MaternalColors.CardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectRole(UserRole.EXPECTANT_MOTHER) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaternalColors.MotherPrimaryContainer,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Face,
                                    contentDescription = null,
                                    tint = MaternalColors.MotherPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Expectant Mother",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaternalColors.MotherPrimaryDark
                            )
                            Text(
                                text = "Personal pregnancy journey, diet & baby care",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaternalColors.TextSecondary
                            )
                        }

                        if (currentRole == UserRole.EXPECTANT_MOTHER) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Active",
                                tint = MaternalColors.MotherPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Close",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    )
}
