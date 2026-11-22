package com.example.sanraksha.front

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.sanraksha.HealthViewModel
import com.example.sanraksha.PatientHistoryVisitItem
import com.example.sanraksha.PhysicalAssessmentResponseDto
import com.example.sanraksha.UserProfileManager
import com.example.sanraksha.UserRole
import com.example.sanraksha.ui.components.MatriTopAppBar
import com.example.sanraksha.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientHistoryScreen(
    patientId: Long,
    navController: NavHostController,
    healthViewModel: HealthViewModel = viewModel(),
    patientViewModel: PatientViewModel = viewModel(),
    vitalsViewModel: VitalsViewModel = viewModel()
) {
    val patient by patientViewModel.getAPatientById(patientId).collectAsState(initial = null)
    val history by healthViewModel.patientHistory.collectAsState()
    val backendPhysicals by healthViewModel.physicalAssessments.collectAsState()
    val localVitals by vitalsViewModel.getVitalsByPatientId(patientId).collectAsState(initial = emptyList())
    val isLoading by healthViewModel.isLoading.collectAsState()
    val currentRole by UserProfileManager.currentRole.collectAsState()
    val isAsha = currentRole == UserRole.ASHA_WORKER
    val themePrimary = if (isAsha) MaternalColors.AshaPrimary else MaternalColors.MotherPrimary
    val coroutineScope = rememberCoroutineScope()
    var selectedTab by remember { mutableStateOf(0) } // 0 = Physical Assessments & SHAP, 1 = Mental Health (PHQ-9)

    LaunchedEffect(patientId) {
        val bId = Graph.patientRepository.getOrRegisterBackendPatient(patientId)
        if (bId != null) {
            healthViewModel.fetchPatientHistory(bId)
            healthViewModel.fetchPatientPhysicalAssessments(bId)
        }
    }

    Scaffold(
        topBar = {
            MatriTopAppBar(
                title = if (isAsha) "Longitudinal Trajectory" else "My Health Trends & History",
                subtitle = patient?.name ?: "Patient ID #$patientId",
                onBackClick = { navController.popBackStack() },
                actions = {
                    ProfileBadgePill(modifier = Modifier.padding(end = 12.dp))
                }
            )
        }
    ) { padding ->
        val totalAssessments = localVitals.size + history.size
        if (isLoading && totalAssessments == 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = themePrimary)
            }
        } else if (localVitals.isEmpty() && history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "No clinical history recorded yet",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Complete a vitals check or mental health screening to record the first encounter.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = {
                            coroutineScope.launch {
                                val bId = Graph.patientRepository.getOrRegisterBackendPatient(patientId)
                                if (bId != null) {
                                    healthViewModel.fetchPatientHistory(bId)
                                    healthViewModel.fetchPatientPhysicalAssessments(bId)
                                }
                            }
                        },
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("Refresh History")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 60.dp, top = 16.dp)
            ) {
                // Header card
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
                                text = "Patient: ${patient?.name ?: "ID #$patientId"}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Total Vitals: ${localVitals.size}  •  PHQ-9 Visits: ${history.size}  •  Audit Record",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Domain Selection TabRow
                item {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color(0xFFF1F5F9),
                        contentColor = themePrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = {
                                Text(
                                    "Physical Vitals (${localVitals.size})",
                                    fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp
                                )
                            }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = {
                                Text(
                                    "Mental Health (${history.size})",
                                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp
                                )
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // TAB 0: PHYSICAL VITALS & DEFERRED SHAP EXPLANATIONS
                if (selectedTab == 0) {
                    if (localVitals.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No physical vitals assessments recorded yet.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    } else {
                        item {
                            Text(
                                text = "Chronological Physical Assessments",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        // Local vitals reversed to show chronological/most recent first
                        itemsIndexed(localVitals.reversed()) { index, vital ->
                            val backendMatch = backendPhysicals.find { it.clientAssessmentUuid == vital.assessmentUuid }
                            PhysicalTimelineCard(
                                assessmentNumber = localVitals.size - index,
                                vital = vital,
                                backendItem = backendMatch,
                                themePrimary = themePrimary,
                                onRetryShap = {
                                    backendMatch?.let {
                                        healthViewModel.retryAssessmentExplanation(it.assessmentId, patientId)
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }

                // TAB 1: MENTAL HEALTH (PHQ-9) TRAJECTORY
                if (selectedTab == 1) {
                    if (history.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No mental health screenings logged yet.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    } else {
                        // Visual Trajectory Chart
                        if (history.size >= 2) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "PHQ-9 Score Progression Across Visits",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = themePrimary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Threshold line at score 10 (Clinical At-Risk Cutoff)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Native Compose Canvas Line Chart
                                        PhqTrendCanvas(visits = history)
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }

                        item {
                            Text(
                                text = "Visit Timeline",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        // Chronological cards for all visits
                        itemsIndexed(history) { index, item ->
                            VisitTimelineCard(visitNumber = index + 1, item = item, themePrimary = themePrimary)
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PhysicalTimelineCard(
    assessmentNumber: Int,
    vital: Vitals,
    backendItem: PhysicalAssessmentResponseDto?,
    themePrimary: Color,
    onRetryShap: () -> Unit = {}
) {
    val isHighRisk = vital.predictedRisk == 1
    val probPercent = vital.riskProbability?.let { "${(it * 100).toInt()}%" } ?: "N/A"
    var expanded by remember { mutableStateOf(false) }

    val explanationStatus = when {
        vital.syncStatus == "LEGACY_LOCAL" -> "LEGACY"
        vital.syncStatus == "PENDING" -> "PENDING_SYNC"
        backendItem != null -> backendItem.explanationStatus
        else -> "AWAITING_SYNC_DATA"
    }

    val explanation = backendItem?.explanation

    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isHighRisk) MaternalColors.StatusUrgentContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Sequence #, Date, Risk Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (isHighRisk) MaternalColors.StatusUrgent else MaternalColors.StatusRoutine),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#$assessmentNumber",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Physical Check #$assessmentNumber",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = vital.date.ifBlank { "Recorded Assessment" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isHighRisk) MaternalColors.StatusCriticalContainer else MaternalColors.StatusRoutineContainer
                ) {
                    Text(
                        text = if (isHighRisk) "HIGH RISK ($probPercent)" else "LOW RISK ($probPercent)",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isHighRisk) MaternalColors.StatusCritical else MaternalColors.StatusRoutine,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(10.dp))

            // Clinical Inputs Grid (Strictly mg/dL for Blood Sugar)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Blood Pressure", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "${vital.Systolic_BP.toInt()}/${vital.Diastolic.toInt()} mmHg",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Blood Sugar", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val bsDisplay = if (vital.syncStatus == "LEGACY_LOCAL") {
                        if (vital.BS > 0f && vital.BS < 30f) "${vital.BS} mmol/L (Legacy)"
                        else if (vital.BS <= 0f) "Unavailable"
                        else "${vital.BS.toInt()} (Unit Unknown)"
                    } else {
                        "${vital.BS.toInt()} mg/dL"
                    }
                    val isBsHigh = vital.syncStatus != "LEGACY_LOCAL" && vital.BS >= 140f
                    Text(
                        text = bsDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (isBsHigh) MaternalColors.StatusUrgent else MaterialTheme.colorScheme.onSurface
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("BMI / Pulse", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "${vital.BMI} • ${vital.Heart_Rate.toInt()} bpm",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sync and Explanation Status Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Sync status label
                val syncText = when (vital.syncStatus) {
                    "SYNCED" -> "Synced"
                    "PENDING" -> "Offline (Pending)"
                    "LEGACY_LOCAL" -> "Legacy Local"
                    else -> vital.syncStatus
                }
                val syncColor = when (vital.syncStatus) {
                    "SYNCED" -> MaternalColors.StatusRoutine
                    "PENDING" -> MaternalColors.StatusUrgent
                    else -> MaternalColors.TextMuted
                }
                Text(
                    text = "Sync: $syncText",
                    style = MaterialTheme.typography.bodySmall,
                    color = syncColor,
                    fontWeight = FontWeight.SemiBold
                )

                // Explanation status badge
                when (explanationStatus) {
                    "COMPLETED" -> {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaternalColors.AshaPrimaryContainer,
                            modifier = Modifier.clickable { expanded = !expanded }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("SHAP Available", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaternalColors.AshaPrimaryDark)
                                Icon(
                                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaternalColors.AshaPrimaryDark
                                )
                            }
                        }
                    }
                    "PENDING" -> {
                        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFE2E8F0)) {
                            Text("SHAP In Progress...", fontSize = 11.sp, color = Color(0xFF475569), modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                        }
                    }
                    "FAILED" -> {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaternalColors.StatusCriticalContainer,
                            modifier = Modifier.clickable { onRetryShap() }
                        ) {
                            Text("SHAP Failed (Retry)", fontSize = 11.sp, color = MaternalColors.StatusCritical, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                        }
                    }
                    "NOT_REQUESTED" -> {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFEF3C7),
                            modifier = Modifier.clickable { onRetryShap() }
                        ) {
                            Text("SHAP Pending (Generate)", fontSize = 11.sp, color = Color(0xFF92400E), fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                        }
                    }
                    "PENDING_SYNC" -> {
                        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFFEF3C7)) {
                            Text("SHAP Deferred", fontSize = 11.sp, color = Color(0xFF92400E), modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                        }
                    }
                    "LEGACY" -> {
                        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFF1F5F9)) {
                            Text("Historical Record", fontSize = 11.sp, color = Color(0xFF64748B), modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                        }
                    }
                    else -> {
                        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFF1F5F9)) {
                            Text("Synced (SHAP Pending)", fontSize = 11.sp, color = Color(0xFF64748B), modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                        }
                    }
                }
            }

            // Expanded SHAP Explanation Details (strictly linked to this assessment)
            if (expanded && explanation != null) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Key Risk Influencing Factors (Explainable AI):",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = themePrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (explanation.topRiskDrivers.isNotEmpty()) {
                    explanation.topRiskDrivers.forEach { driver ->
                        Text("• $driver", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                } else {
                    Text("• Physiological vitals aligned with baseline parameters.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                if (explanation.humanGuidance.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Clinical Action Recommendations:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaternalColors.StatusUrgent
                    )
                    explanation.humanGuidance.forEach { guide ->
                        Text("• $guide", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
fun VisitTimelineCard(visitNumber: Int, item: PatientHistoryVisitItem, themePrimary: Color) {
    val isUrgent = item.urgentSafetyFlag > 0

    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUrgent) MaternalColors.StatusCriticalContainer else MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (isUrgent) MaternalColors.StatusCritical else themePrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#$visitNumber",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Visit $visitNumber — ${item.visitDate}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        val timing = when {
                            item.trimester == "Postpartum" -> "Postpartum Follow-up"
                            item.gestationalAge != null -> "${item.gestationalAge} weeks (${item.trimester})"
                            else -> item.trimester
                        }
                        Text(text = timing, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                if (isUrgent) {
                    Surface(shape = RoundedCornerShape(8.dp), color = MaternalColors.StatusCriticalContainer) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = MaternalColors.StatusCritical, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Urgent Safety", style = MaterialTheme.typography.labelSmall, color = MaternalColors.StatusCritical, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(10.dp))

            // Scores and Risk Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("PHQ-9 Score", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "${item.totalScore} / 27 (${item.severity ?: "N/A"})",
                        fontWeight = FontWeight.Bold,
                        color = if (item.atRisk == 1) MaternalColors.StatusUrgent else MaternalColors.StatusRoutine
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Contextual Risk", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val riskProb = item.riskProbability?.let { "${(it * 100).toInt()}%" } ?: "N/A"
                    Text(
                        text = "$riskProb (${item.riskCategory ?: "Unassessed"})",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Trajectory indicators
            if (item.trend != null && item.trend != "insufficient_data") {
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Score Delta:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val delta = item.scoreChange?.let { if (it > 0) "+$it" else "$it" } ?: "0"
                    Text(
                        text = "$delta pts (${item.trend.replaceFirstChar { it.uppercase() }})",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = when (item.trend) {
                            "increasing" -> MaternalColors.StatusCritical
                            "decreasing" -> MaternalColors.StatusRoutine
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }

            // Vitals summary if present
            if (item.systolicBp != null || item.heartRate != null) {
                Spacer(modifier = Modifier.height(8.dp))
                val bp = if (item.systolicBp != null) "${item.systolicBp.toInt()}/${item.diastolicBp?.toInt() ?: 0} mmHg" else null
                val hr = if (item.heartRate != null) "${item.heartRate.toInt()} bpm" else null
                val vitalsStr = listOfNotNull(bp, hr).joinToString(" • ")
                Text(
                    text = "Vitals: $vitalsStr",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun PhqTrendCanvas(visits: List<PatientHistoryVisitItem>) {
    if (visits.isEmpty()) return

    val density = LocalDensity.current
    val paddingX = with(density) { 14.dp.toPx() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        // Y-axis header indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Y-Axis: PHQ-9 Score (0–27)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaternalColors.TextSecondary,
                fontSize = 11.sp
            )
            Text(
                text = "Cutoff ≥ 10 At-Risk",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaternalColors.StatusCritical,
                fontSize = 11.sp
            )
        }

        // Main Chart Row: Y-Axis Ticks + Canvas Plot Area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            // Y-Axis Ticks Column
            Column(
                modifier = Modifier
                    .width(36.dp)
                    .fillMaxHeight()
                    .padding(vertical = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "27",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaternalColors.TextSecondary,
                    fontSize = 10.sp
                )
                Text(
                    text = "10",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaternalColors.StatusCritical,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
                Text(
                    text = "0",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaternalColors.TextSecondary,
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Canvas Plot Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 6.dp)
                ) {
                    val width = size.width
                    val height = size.height
                    val maxScore = 27f
                    val effWidth = width - (2 * paddingX)
                    val stepX = if (visits.size > 1) effWidth / (visits.size - 1) else effWidth

                    // Baseline gridline (Score = 0)
                    drawLine(
                        color = Color.LightGray.copy(alpha = 0.5f),
                        start = Offset(0f, height),
                        end = Offset(width, height),
                        strokeWidth = 1.5f
                    )

                    // Top boundary gridline (Score = 27)
                    drawLine(
                        color = Color.LightGray.copy(alpha = 0.3f),
                        start = Offset(0f, 0f),
                        end = Offset(width, 0f),
                        strokeWidth = 1f
                    )

                    // 10-score clinical cutoff guideline
                    val cutoffY = height - (10f / maxScore) * height
                    drawLine(
                        color = MaternalColors.StatusCriticalBorder,
                        start = Offset(0f, cutoffY),
                        end = Offset(width, cutoffY),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )

                    // Compute points
                    val points = visits.mapIndexed { index, v ->
                        val x = if (visits.size > 1) paddingX + (index * stepX) else width / 2f
                        val clampedScore = v.totalScore.coerceIn(0, 27).toFloat()
                        val y = height - (clampedScore / maxScore) * height
                        Offset(x, y)
                    }

                    // Draw connecting line
                    for (i in 0 until points.size - 1) {
                        drawLine(
                            color = MaternalColors.AshaPrimary,
                            start = points[i],
                            end = points[i + 1],
                            strokeWidth = 4f
                        )
                    }

                    // Draw data points with distinct colored markers
                    points.forEachIndexed { idx, p ->
                        val v = visits[idx]
                        val dotColor = when {
                            v.urgentSafetyFlag > 0 -> MaternalColors.StatusCritical
                            v.atRisk > 0 -> MaternalColors.StatusUrgent
                            else -> MaternalColors.StatusRoutine
                        }
                        drawCircle(color = Color.White, radius = 9f, center = p)
                        drawCircle(color = dotColor, radius = 6f, center = p)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // X-Axis Visits Row (aligned under canvas)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 42.dp + 14.dp, end = 14.dp),
            horizontalArrangement = if (visits.size > 1) Arrangement.SpaceBetween else Arrangement.Center
        ) {
            for ((index, v) in visits.withIndex()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Visit ${index + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaternalColors.TextPrimary,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "Score: ${v.totalScore}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = if (v.totalScore >= 10) MaternalColors.StatusCritical else MaternalColors.TextSecondary,
                        fontSize = 10.sp
                    )
                    if (v.visitDate.isNotBlank()) {
                        Text(
                            text = v.visitDate.take(10),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaternalColors.TextSecondary,
                            fontSize = 9.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // X-Axis Title Label
        Text(
            text = "X-Axis: Timeline (Visits Chronology)",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaternalColors.TextSecondary,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            fontSize = 11.sp
        )
    }
}
