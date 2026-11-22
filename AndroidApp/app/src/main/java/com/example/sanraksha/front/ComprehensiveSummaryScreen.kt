package com.example.sanraksha.front

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.sanraksha.*
import com.example.sanraksha.ui.components.MatriTopAppBar
import com.example.sanraksha.ui.components.PrimaryPillButton
import com.example.sanraksha.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComprehensiveSummaryScreen(
    patientId: Long,
    navController: NavHostController,
    healthViewModel: HealthViewModel = viewModel(),
    patientViewModel: PatientViewModel = viewModel()
) {
    val patient by patientViewModel.getAPatientById(patientId).collectAsState(initial = null)
    val summary by healthViewModel.comprehensiveSummary.collectAsState()
    val isLoading by healthViewModel.isLoading.collectAsState()
    val errorMessage by healthViewModel.errorMessage.collectAsState()
    val currentRole by UserProfileManager.currentRole.collectAsState()
    val isAsha = currentRole == UserRole.ASHA_WORKER
    val themePrimary = if (isAsha) MaternalColors.AshaPrimary else MaternalColors.MotherPrimary

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var backendPatientId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(patientId) {
        val bId = Graph.patientRepository.getOrRegisterBackendPatient(patientId)
        backendPatientId = bId
        if (bId != null) {
            healthViewModel.fetchComprehensiveSummary(bId)
        }
    }

    Scaffold(
        topBar = {
            MatriTopAppBar(
                title = UserProfileManager.getComprehensiveSummaryTitle(),
                subtitle = "Multidisciplinary Clinical Summary",
                onBackClick = { navController.popBackStack() },
                actions = {
                    ProfileBadgePill(modifier = Modifier.padding(end = 12.dp))
                }
            )
        }
    ) { padding ->
        if (isLoading && summary == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = themePrimary)
            }
        } else if (summary == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Text(text = errorMessage ?: "No summary records available.", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            coroutineScope.launch {
                                val bId = backendPatientId ?: Graph.patientRepository.getOrRegisterBackendPatient(patientId)
                                backendPatientId = bId
                                if (bId != null) {
                                    healthViewModel.fetchComprehensiveSummary(bId)
                                }
                            }
                        },
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("Retry Loading")
                    }
                }
            }
        } else {
            val res = summary!!
            val statusColor = when {
                res.overallHealthStatus.contains("Emergency") -> MaternalColors.StatusCritical
                res.overallHealthStatus.contains("Urgent") -> MaternalColors.StatusUrgent
                res.overallHealthStatus.contains("Follow-up") -> MaternalColors.StatusTimely
                res.overallHealthStatus.contains("Routine") -> MaternalColors.StatusRoutine
                else -> MaternalColors.TextPrimary
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Banner
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = themePrimary.copy(alpha = 0.08f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isAsha) "Maternal Health Dossier • ${res.name}" else "My Complete Health Report • ${res.name}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaternalColors.TextPrimary
                        )
                        Text(
                            text = "Patient ID: #${res.patientId}  •  State: ${res.state}  •  ${res.trimester}",
                            fontSize = 13.sp,
                            color = MaternalColors.TextSecondary
                        )
                        Text(
                            text = "Total Logged Encounters: ${res.totalVisits}  •  Status: ${res.pregnancyStatus.uppercase()}",
                            fontSize = 12.sp,
                            color = MaternalColors.TextMuted
                        )
                    }
                }

                // Transparent Rule-Based Overall Health Status
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            res.overallHealthStatus.contains("Emergency") -> MaternalColors.StatusCriticalContainer
                            res.overallHealthStatus.contains("Urgent") -> MaternalColors.StatusUrgentContainer
                            res.overallHealthStatus.contains("Follow-up") -> MaternalColors.StatusTimelyContainer
                            res.overallHealthStatus.contains("Routine") -> MaternalColors.StatusRoutineContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (res.overallHealthStatus.contains("Routine")) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = null,
                                tint = statusColor
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = res.overallHealthStatus,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = statusColor
                            )
                        }
                        Text(
                            text = res.overallStatusExplanation,
                            fontSize = 13.sp,
                            color = MaternalColors.TextPrimary
                        )
                    }
                }

                // 1. Physical Vitals & SHAP Summary
                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("1. Physical Maternal Vitals", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = themePrimary)
                        if (res.physicalHealth.hasData) {
                            val v = res.physicalHealth.latestVitals
                            Text("Risk Classification: ${res.physicalHealth.predictionLabel ?: "Normal"}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("BP: ${v?.get("Systolic_BP")}/${v?.get("Diastolic")} mmHg  •  Sugar: ${v?.get("BS")} mg/dL  •  BMI: ${v?.get("BMI")}", fontSize = 12.sp, color = MaternalColors.TextSecondary)

                            res.physicalHealth.shapExplanation?.let { shap ->
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Top Influencing Factors (Explainable AI):", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = themePrimary)
                                shap.topRiskDrivers.forEach { driver ->
                                    Text("• $driver", fontSize = 12.sp, color = MaternalColors.TextPrimary)
                                }
                            }
                        } else {
                            Text("Physical vitals not recorded yet.", fontSize = 12.sp, color = MaternalColors.TextSecondary)
                        }
                    }
                }

                // 2. Mental Health Screening
                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("2. Maternal Mental Health (PHQ-9)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = themePrimary)
                        if (res.mentalHealth.hasData) {
                            Text("Total Score: ${res.mentalHealth.totalScore} / 27 (${res.mentalHealth.severity})", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("Trajectory: ${res.mentalHealth.longitudinalTrend?.replace('_', ' ') ?: "Baseline"}", fontSize = 12.sp, color = MaternalColors.TextSecondary)
                            if (res.mentalHealth.urgentSafetyFlag) {
                                Text("URGENT SAFETY ALERT: Thoughts of self-harm reported. Tele-MANAS 14416.", color = MaternalColors.StatusCritical, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        } else {
                            Text("PHQ-9 screening not recorded yet.", fontSize = 12.sp, color = MaternalColors.TextSecondary)
                        }
                    }
                }

                // 3. Nutrition Assessment
                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("3. Maternal Diet & Nutrition (ICMR-NIN 2020)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = themePrimary)
                        if (res.nutrition.hasData) {
                            res.nutrition.currentBmi?.let {
                                Text("BMI: $it kg/m² (${res.nutrition.bmiCategory ?: "Normal"})  •  Weight Gain: +${res.nutrition.weightGainKg ?: 0f} kg", fontSize = 12.sp)
                            }
                            if (res.nutrition.foodInsecurity) {
                                Text("Household food access difficulty reported.", color = MaternalColors.StatusUrgent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            if (res.nutrition.gaps.isNotEmpty()) {
                                Text("Gaps: ${res.nutrition.gaps.joinToString(", ")}", fontSize = 12.sp, color = MaternalColors.TextSecondary)
                            } else {
                                Text("Nutrient intake meets pregnancy reference standard.", fontSize = 12.sp, color = MaternalColors.StatusRoutine)
                            }
                        } else {
                            Text("Nutrition assessment not recorded yet.", fontSize = 12.sp, color = MaternalColors.TextSecondary)
                        }
                    }
                }

                // 4. Immunization Tracking
                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("4. Maternal Immunization Status (Td UIP)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = themePrimary)
                        Text("Compliance: ${res.immunization.overallCompliance.replace('_', ' ').uppercase()}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        if (res.immunization.completedDoses.isNotEmpty()) {
                            Text("Completed: ${res.immunization.completedDoses.joinToString(", ")}", fontSize = 12.sp, color = MaternalColors.StatusRoutine)
                        }
                        if (res.immunization.overdueDoses.isNotEmpty()) {
                            Text("Overdue: ${res.immunization.overdueDoses.joinToString(", ")}", fontSize = 12.sp, color = MaternalColors.StatusCritical, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // 5. Consolidated Action Plan
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("5. Prioritized Care Plan (${res.actionPlan.size} Items)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = themePrimary)
                        res.actionPlan.take(4).forEach { act ->
                            Text("• [${act.urgency.uppercase()}] ${act.actionText}", fontSize = 12.sp, color = MaternalColors.TextPrimary, modifier = Modifier.padding(vertical = 1.dp))
                        }
                    }
                }

                // Action Plan Navigation Button
                PrimaryPillButton(
                    text = "Open Interactive ASHA Action Checklist",
                    onClick = { navController.navigate(Screens.ActionPlan.passId(patientId)) },
                    containerColor = themePrimary,
                    modifier = Modifier.fillMaxWidth()
                )

                // Scientific Disclaimer
                Text(
                    text = res.scientificDisclaimer,
                    fontSize = 11.sp,
                    color = MaternalColors.TextMuted,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
