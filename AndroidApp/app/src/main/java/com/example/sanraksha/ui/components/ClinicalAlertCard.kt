package com.example.sanraksha.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sanraksha.ui.theme.MaternalCardShape
import com.example.sanraksha.ui.theme.MaternalColors

/**
 * Supported 5 clinical urgency tiers in MatriAarogya.
 */
enum class ClinicalUrgencyTier(
    val levelName: String,
    val containerColor: Color,
    val borderColor: Color,
    val contentColor: Color,
    val icon: ImageVector
) {
    EMERGENCY(
        levelName = "EMERGENCY ACTION",
        containerColor = MaternalColors.StatusCriticalContainer,
        borderColor = MaternalColors.StatusCriticalBorder,
        contentColor = MaternalColors.StatusCritical,
        icon = Icons.Default.Warning
    ),
    URGENT(
        levelName = "URGENT ACTION (24–48h)",
        containerColor = MaternalColors.StatusUrgentContainer,
        borderColor = MaternalColors.StatusUrgentBorder,
        contentColor = MaternalColors.StatusUrgent,
        icon = Icons.Default.Warning
    ),
    TIMELY(
        levelName = "TIMELY ACTION (7 Days)",
        containerColor = MaternalColors.StatusTimelyContainer,
        borderColor = MaternalColors.StatusTimelyBorder,
        contentColor = MaternalColors.StatusTimely,
        icon = Icons.Default.DateRange
    ),
    ROUTINE(
        levelName = "ROUTINE CARE",
        containerColor = MaternalColors.StatusRoutineContainer,
        borderColor = MaternalColors.StatusRoutineBorder,
        contentColor = MaternalColors.StatusRoutine,
        icon = Icons.Default.CheckCircle
    ),
    INFO(
        levelName = "CLINICAL GUIDANCE",
        containerColor = MaternalColors.StatusInfoContainer,
        borderColor = MaternalColors.StatusInfoBorder,
        contentColor = MaternalColors.StatusInfo,
        icon = Icons.Default.Info
    );

    companion object {
        fun fromString(urgency: String?): ClinicalUrgencyTier {
            return when (urgency?.lowercase()) {
                "emergency" -> EMERGENCY
                "urgent" -> URGENT
                "timely" -> TIMELY
                "routine" -> ROUTINE
                else -> INFO
            }
        }
    }
}

/**
 * Standardized MatriAarogya 5-Tier Clinical Alert & Action Card.
 * Adheres to MoHFW clinical urgency distinction and provides actionable frontline buttons.
 */
@Composable
fun ClinicalAlertCard(
    urgencyTier: ClinicalUrgencyTier,
    triggerTitle: String,
    actionText: String,
    modifier: Modifier = Modifier,
    timeframe: String? = null,
    responsiblePerson: String? = null,
    ruleCitation: String? = null,
    onMarkDone: (() -> Unit)? = null,
    onRecordReferral: (() -> Unit)? = null,
    isDone: Boolean = false
) {
    Card(
        shape = MaternalCardShape,
        colors = CardDefaults.cardColors(containerColor = urgencyTier.containerColor),
        border = BorderStroke(1.dp, urgencyTier.borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Urgency Tier Header Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = urgencyTier.icon,
                        contentDescription = urgencyTier.levelName,
                        tint = urgencyTier.contentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = urgencyTier.levelName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = urgencyTier.contentColor
                    )
                }

                if (!timeframe.isNullOrBlank()) {
                    Text(
                        text = timeframe,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaternalColors.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Trigger & Clinical Finding
            Text(
                text = triggerTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaternalColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Recommended Action Description
            Text(
                text = actionText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaternalColors.TextPrimary
            )

            // Metadata: Responsible Person & Rule Citation
            if (!responsiblePerson.isNullOrBlank() || !ruleCitation.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (!responsiblePerson.isNullOrBlank()) {
                        Text(
                            text = "Assigned: $responsiblePerson",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaternalColors.TextSecondary
                        )
                    }
                    if (!ruleCitation.isNullOrBlank()) {
                        Text(
                            text = ruleCitation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaternalColors.TextMuted
                        )
                    }
                }
            }

            // Action Buttons Row (Mark Done & Record Referral)
            if (onMarkDone != null || onRecordReferral != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (onMarkDone != null) {
                        Button(
                            onClick = onMarkDone,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDone) MaternalColors.StatusRoutine.copy(alpha = 0.5f)
                                else MaternalColors.StatusRoutine
                            ),
                            shape = MaternalCardShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isDone) "Completed" else "Mark Done",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (onRecordReferral != null) {
                        OutlinedButton(
                            onClick = onRecordReferral,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            shape = MaternalCardShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(
                                text = "Record Referral",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
