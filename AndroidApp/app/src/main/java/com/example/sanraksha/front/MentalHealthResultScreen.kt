package com.example.sanraksha.front

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.sanraksha.HealthViewModel
import com.example.sanraksha.UserProfileManager
import com.example.sanraksha.UserRole
import com.example.sanraksha.ui.components.MatriTopAppBar
import com.example.sanraksha.ui.components.PrimaryPillButton
import com.example.sanraksha.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MentalHealthResultScreen(
    patientId: Long,
    navController: NavHostController,
    healthViewModel: HealthViewModel = viewModel()
) {
    val assessment by healthViewModel.latestAssessment.collectAsState()
    val isLoading by healthViewModel.isLoading.collectAsState()
    val currentRole by UserProfileManager.currentRole.collectAsState()
    val isAsha = currentRole == UserRole.ASHA_WORKER
    val themePrimary = if (isAsha) MaternalColors.AshaPrimary else MaternalColors.MotherPrimary
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var backendPatientId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(patientId) {
        if (healthViewModel.latestAssessment.value == null) {
            val bId = Graph.patientRepository.getOrRegisterBackendPatient(patientId)
            backendPatientId = bId
            if (bId != null) {
                healthViewModel.fetchLatestAssessment(bId)
            }
        }
    }

    Scaffold(
        topBar = {
            MatriTopAppBar(
                title = if (isAsha) "Clinical Assessment Results" else "My Mental Health Results",
                subtitle = "Comprehensive PHQ-9 & Risk Report",
                onBackClick = { navController.popBackStack() },
                actions = {
                    ProfileBadgePill(modifier = Modifier.padding(end = 12.dp))
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isLoading && assessment == null) {
                Box(modifier = Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = themePrimary)
                }
                return@Scaffold
            }

            if (assessment == null) {
                Box(modifier = Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Text("No recent assessment available.", style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedButton(
                            onClick = {
                                coroutineScope.launch {
                                    val bId = backendPatientId ?: Graph.patientRepository.getOrRegisterBackendPatient(patientId)
                                    backendPatientId = bId
                                    if (bId != null) {
                                        healthViewModel.fetchLatestAssessment(bId)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("Retry Loading")
                        }
                    }
                }
                return@Scaffold
            }

            val res = assessment!!
            val isUrgent = res.safetyFlag || res.currentScreening.urgentFlag

            // ── SECTION 1: TOP PRIORITY EMERGENCY SAFETY ESCALATION BANNER ────────────
            if (isUrgent) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaternalColors.StatusCriticalContainer),
                    border = BorderStroke(1.5.dp, MaternalColors.StatusCriticalBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = "Urgent Safety Alert",
                                tint = MaternalColors.StatusCritical,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "URGENT SAFETY ESCALATION",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaternalColors.StatusCritical
                            )
                        }

                        Text(
                            text = res.urgentMessage
                                ?: "Patient endorsed thoughts of self-harm or feeling hopeless (Question 9 answered positively). " +
                                  "Do NOT leave the mother unaccompanied. Ensure a family member remains present and facilitate immediate clinical evaluation.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaternalColors.StatusCritical,
                            fontWeight = FontWeight.SemiBold
                        )

                        // 24/7 Tele-MANAS Helpline Button
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:14416"))
                                context.startActivity(intent)
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaternalColors.StatusCritical),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Call Tele-MANAS: 14416 (24/7 Free Helpline)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            // ── SECTION 2: STANDARDIZED PHQ-9 SCORE DISCLOSURE ─────────────────────────
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Standardized PHQ-9 Screening Result",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = themePrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Total Score", style = MaterialTheme.typography.bodySmall, color = MaternalColors.TextSecondary)
                            Text(
                                text = "${res.currentScreening.phq9Score} / 27",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (res.currentScreening.screenPositive) MaternalColors.StatusUrgent else MaternalColors.StatusRoutine
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Severity Level", style = MaterialTheme.typography.bodySmall, color = MaternalColors.TextSecondary)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = when (res.currentScreening.severity) {
                                    "Severe", "Moderately Severe" -> MaternalColors.StatusCriticalContainer
                                    "Moderate" -> MaternalColors.StatusUrgentContainer
                                    "Mild" -> MaternalColors.StatusTimelyContainer
                                    else -> MaternalColors.StatusRoutineContainer
                                }
                            ) {
                                Text(
                                    text = res.currentScreening.severity ?: "Minimal",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = when (res.currentScreening.severity) {
                                        "Severe", "Moderately Severe" -> MaternalColors.StatusCritical
                                        "Moderate" -> MaternalColors.StatusUrgent
                                        "Mild" -> MaternalColors.StatusTimely
                                        else -> MaternalColors.StatusRoutine
                                    }
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Screening Outcome:", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = if (res.currentScreening.screenPositive) "At-Risk (Score ≥ 10)" else "Low Risk (Score < 10)",
                            fontWeight = FontWeight.Bold,
                            color = if (res.currentScreening.screenPositive) MaternalColors.StatusUrgent else MaternalColors.StatusRoutine
                        )
                    }
                }
            }

            // ── SECTION 3: CONTEXTUAL RISK ASSESSMENT ─────────────────────────────────
            res.contextualRisk?.let { ctx ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Psychosocial Context & Life Determinants",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = themePrimary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Baseline Vulnerability", style = MaterialTheme.typography.bodySmall, color = MaternalColors.TextSecondary)
                                Text(
                                    text = "${(ctx.probability * 100).toInt()}%",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = when (ctx.category) {
                                        "Elevated" -> MaternalColors.StatusCritical
                                        "Moderate" -> MaternalColors.StatusUrgent
                                        else -> MaternalColors.StatusRoutine
                                    }
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Vulnerability Tier", style = MaterialTheme.typography.bodySmall, color = MaternalColors.TextSecondary)
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = when (ctx.category) {
                                        "Elevated" -> MaternalColors.StatusCriticalContainer
                                        "Moderate" -> MaternalColors.StatusUrgentContainer
                                        else -> MaternalColors.StatusRoutineContainer
                                    }
                                ) {
                                    val catLabel = when (ctx.category) {
                                        "Elevated" -> "High Vulnerability"
                                        "Moderate" -> "Moderate Vulnerability"
                                        else -> "Low Vulnerability"
                                    }
                                    Text(
                                        text = catLabel,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = when (ctx.category) {
                                            "Elevated" -> MaternalColors.StatusCritical
                                            "Moderate" -> MaternalColors.StatusUrgent
                                            else -> MaternalColors.StatusRoutine
                                        }
                                    )
                                }
                            }
                        }

                        val cleanExplanation = ctx.explanation?.substringBefore(" Note: Demographic factor(s)") ?: ctx.explanation
                        if (cleanExplanation != null) {
                            Text(
                                text = cleanExplanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaternalColors.TextSecondary
                            )
                        }

                        if (ctx.imputationApplied && ctx.imputedFields.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaternalColors.StatusUrgentContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Info,
                                        contentDescription = null,
                                        tint = MaternalColors.StatusUrgent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Notice: The following factor(s) were skipped during assessment: [${ctx.imputedFields.joinToString(", ")}].",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaternalColors.StatusUrgent,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── SECTION 4: LONGITUDINAL TRAJECTORY & HISTORY ───────────────────────────
            val long = res.longitudinal
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Visit-to-Visit Mood Tracking",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaternalColors.TextPrimary
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Visit Number:", color = MaternalColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                        Text("Visit #${long.visitCount}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Score Delta:", color = MaternalColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = when {
                                long.phq9Change == null -> "First Checkup (Baseline)"
                                long.phq9Change > 0 -> "+${long.phq9Change} pts (Mood Worsened)"
                                long.phq9Change < 0 -> "${long.phq9Change} pts (Mood Improved)"
                                else -> "0 pts (Stable)"
                            },
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = when {
                                (long.phq9Change ?: 0) > 0 -> MaternalColors.StatusCritical
                                (long.phq9Change ?: 0) < 0 -> MaternalColors.StatusRoutine
                                else -> MaternalColors.TextPrimary
                            }
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Trajectory Direction:", color = MaternalColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = when (long.trend) {
                                "increasing" -> "Worsening Trend"
                                "decreasing" -> "Improving Trend"
                                "stable" -> "Stable"
                                else -> "Baseline Assessment"
                            },
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Prior Elevated Screenings:", color = MaternalColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                        Text("${long.previousElevatedScreenings}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // ── SECTION 5: ACTIONABLE GUIDANCE FOR ASHA WORKER (ZERO EMOJIS) ───────────
            val guidanceList = res.actionableGuidance
            if (guidanceList.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaternalColors.StatusRoutine,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Actionable Steps for ASHA Worker",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaternalColors.StatusRoutine
                            )
                        }

                        Text(
                            text = "Step-by-step guidance tailored to the patient's current risk assessment:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaternalColors.TextSecondary
                        )

                        guidanceList.forEach { action ->
                            val cleanAction = action.removePrefix("🚨 ").removePrefix("⚠️ ").removePrefix("• ")
                            val isCritical = action.startsWith("🚨") || action.contains("CRITICAL") || isUrgent
                            val isWarning = action.startsWith("⚠️") || action.contains("WORSENING")
                            val cardBg = when {
                                isCritical -> MaternalColors.StatusCriticalContainer
                                isWarning -> MaternalColors.StatusUrgentContainer
                                else -> MaternalColors.StatusRoutineContainer
                            }
                            val borderClr = when {
                                isCritical -> MaternalColors.StatusCriticalBorder
                                isWarning -> MaternalColors.StatusUrgentBorder
                                else -> MaternalColors.StatusRoutineBorder
                            }
                            val textClr = when {
                                isCritical -> MaternalColors.StatusCritical
                                isWarning -> MaternalColors.StatusUrgent
                                else -> MaternalColors.StatusRoutine
                            }

                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = cardBg),
                                border = BorderStroke(1.dp, borderClr),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = when {
                                            isCritical -> Icons.Default.Warning
                                            isWarning -> Icons.Default.Info
                                            else -> Icons.Default.Check
                                        },
                                        contentDescription = null,
                                        tint = textClr,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = cleanAction,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (isCritical || isWarning) FontWeight.SemiBold else FontWeight.Normal,
                                        color = MaternalColors.TextPrimary,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── SECTION 6: SCIENTIFIC TRANSPARENCY DISCLAIMER ─────────────────────────
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaternalColors.StatusInfoContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaternalColors.StatusInfo)
                    Text(
                        text = "Clinical DSS Notice: This screening tool is designed to assist frontline healthcare workers. It does not replace formal psychiatric assessment or medical evaluation by a licensed physician.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaternalColors.StatusInfo
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ── SECTION 7: ACTION BUTTONS ─────────────────────────────────────────────
            PrimaryPillButton(
                text = "View Patient Timeline & History",
                leadingIcon = Icons.Default.DateRange,
                onClick = { navController.navigate(Screens.PatientHistory.passId(patientId)) },
                containerColor = themePrimary,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = {
                    navController.popBackStack(Screens.Profile.passId(patientId), inclusive = false)
                },
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Back to Patient Profile")
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
