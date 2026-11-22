package com.example.sanraksha.front

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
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
import com.example.sanraksha.ui.components.ClinicalAlertCard
import com.example.sanraksha.ui.components.ClinicalUrgencyTier
import com.example.sanraksha.ui.components.MatriTopAppBar
import com.example.sanraksha.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActionPlanScreen(
    patientId: Long,
    navController: NavHostController,
    healthViewModel: HealthViewModel = viewModel(),
    patientViewModel: PatientViewModel = viewModel()
) {
    val patient by patientViewModel.getAPatientById(patientId).collectAsState(initial = null)
    val actionPlan by healthViewModel.actionPlan.collectAsState()
    val isLoading by healthViewModel.isLoading.collectAsState()
    val currentRole by UserProfileManager.currentRole.collectAsState()
    val isAsha = currentRole == UserRole.ASHA_WORKER
    val themePrimary = if (isAsha) MaternalColors.AshaPrimary else MaternalColors.MotherPrimary
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var backendPatientId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(patientId) {
        val bId = Graph.patientRepository.getOrRegisterBackendPatient(patientId)
        backendPatientId = bId
        if (bId != null) {
            healthViewModel.fetchActionPlan(bId)
        }
    }

    Scaffold(
        topBar = {
            MatriTopAppBar(
                title = UserProfileManager.getActionPlanScreenTitle(),
                subtitle = "Prioritized Clinical Care & Referrals",
                onBackClick = { navController.popBackStack() },
                actions = {
                    ProfileBadgePill(modifier = Modifier.padding(end = 12.dp))
                }
            )
        }
    ) { padding ->
        if (isLoading && actionPlan == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = themePrimary)
            }
        } else if (actionPlan == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Text(text = "Unable to load action plan.", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            coroutineScope.launch {
                                val bId = backendPatientId ?: Graph.patientRepository.getOrRegisterBackendPatient(patientId)
                                backendPatientId = bId
                                if (bId != null) {
                                    healthViewModel.fetchActionPlan(bId)
                                } else {
                                    Toast.makeText(context, "Patient not registered with cloud server. Connect to internet to sync.", Toast.LENGTH_LONG).show()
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
            val plan = actionPlan
            val allActions = mutableListOf<ActionRecommendationDto>()
            plan?.let {
                allActions.addAll(it.emergencyActions)
                allActions.addAll(it.urgentActions)
                allActions.addAll(it.timelyActions)
                allActions.addAll(it.routineActions)
                allActions.addAll(it.infoActions)
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 40.dp)
            ) {
                // Header Card
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = themePrimary.copy(alpha = 0.08f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (isAsha) "Field Action Plan: ${patient?.name ?: "ID #$patientId"}" else "My Care Plan: ${patient?.name ?: "Mother"}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaternalColors.TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Pending Tasks: ${plan?.pendingCount ?: 0}  •  Completed: ${plan?.completedCount ?: 0}",
                                fontSize = 13.sp,
                                color = MaternalColors.TextSecondary
                            )
                        }
                    }
                }

                if (allActions.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isAsha) "No pending action recommendations for this patient." else "All tasks up to date! Great job caring for you and your baby.",
                                color = MaternalColors.TextSecondary
                            )
                        }
                    }
                } else {
                    items(allActions) { act ->
                        ActionCard(
                            action = act,
                            isAsha = isAsha,
                            onComplete = {
                                coroutineScope.launch {
                                    val bId = backendPatientId ?: Graph.patientRepository.getOrRegisterBackendPatient(patientId)
                                    backendPatientId = bId
                                    if (bId != null) {
                                        healthViewModel.updateActionStatus(
                                            act.actionId,
                                            "completed",
                                            if (isAsha) "Done by ASHA" else "Done by Mother",
                                            bId
                                        )
                                    } else {
                                        Toast.makeText(context, "Patient not registered with cloud server. Connect to internet to sync.", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            onRefer = {
                                coroutineScope.launch {
                                    val bId = backendPatientId ?: Graph.patientRepository.getOrRegisterBackendPatient(patientId)
                                    backendPatientId = bId
                                    if (bId != null) {
                                        healthViewModel.updateActionStatus(
                                            act.actionId,
                                            "referred",
                                            if (isAsha) "Referred to PHC/CHC" else "Consulted Doctor",
                                            bId
                                        )
                                    } else {
                                        Toast.makeText(context, "Patient not registered with cloud server. Connect to internet to sync.", Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActionCard(
    action: ActionRecommendationDto,
    isAsha: Boolean = true,
    onComplete: () -> Unit,
    onRefer: () -> Unit
) {
    val isCompleted = action.status in listOf("completed", "referred")
    val tier = ClinicalUrgencyTier.fromString(action.urgency)

    ClinicalAlertCard(
        urgencyTier = tier,
        triggerTitle = action.triggerObservation,
        actionText = action.actionText,
        timeframe = "Timeframe: ${action.timeframe.replace('_', ' ')}",
        responsiblePerson = action.responsiblePerson,
        ruleCitation = action.ruleSource,
        onMarkDone = if (!isCompleted) onComplete else null,
        onRecordReferral = if (!isCompleted && action.referralRequired) onRefer else null,
        isDone = isCompleted,
        modifier = Modifier.fillMaxWidth()
    )
}
