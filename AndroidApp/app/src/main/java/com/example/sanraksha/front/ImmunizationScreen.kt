package com.example.sanraksha.front

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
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
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImmunizationScreen(
    patientId: Long,
    navController: NavHostController,
    healthViewModel: HealthViewModel = viewModel(),
    patientViewModel: PatientViewModel = viewModel()
) {
    val patient by patientViewModel.getAPatientById(patientId).collectAsState(initial = null)
    val immunizationStatus by healthViewModel.immunizationStatus.collectAsState()
    val isLoading by healthViewModel.isLoading.collectAsState()
    val errorMessage by healthViewModel.errorMessage.collectAsState()
    val currentRole by UserProfileManager.currentRole.collectAsState()
    val isAsha = currentRole == UserRole.ASHA_WORKER
    val themePrimary = if (isAsha) MaternalColors.AshaPrimary else MaternalColors.MotherPrimary

    // Vaccine entry form state
    var selectedVaccine by remember { mutableStateOf("Td-1") }
    var doseNumber by remember { mutableStateOf("1") }
    var administrationDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var cardVerified by remember { mutableStateOf(true) }
    var seasonLabel by remember { mutableStateOf("2024-2025") }

    // Screening entry form state
    var screeningType by remember { mutableStateOf("HBsAg") }
    var screeningResult by remember { mutableStateOf("negative") }
    var screeningDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var referralStatus by remember { mutableStateOf("not_required") }
    var screeningCardVerified by remember { mutableStateOf(true) }
    var followUpNotes by remember { mutableStateOf("") }
    var activeFormTab by remember { mutableIntStateOf(0) } // 0: Vaccine, 1: Screening

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var backendPatientId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(patientId) {
        val bId = Graph.patientRepository.getOrRegisterBackendPatient(patientId)
        backendPatientId = bId
        if (bId != null) {
            healthViewModel.fetchImmunizationStatus(bId)
        }
    }

    Scaffold(
        topBar = {
            MatriTopAppBar(
                title = UserProfileManager.getImmunizationScreenTitle(),
                subtitle = "Universal Immunization Programme (UIP)",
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
            // Header Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = themePrimary.copy(alpha = 0.08f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isAsha) "Mother: ${patient?.name ?: "ID #$patientId"}" else "My Vaccine Protection • ${patient?.name ?: "Mother"}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaternalColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isAsha) {
                            "Universal Immunization Programme (UIP) India — Maternal Td, Additional Protections & HBsAg Screening"
                        } else {
                            "National Health Mission Schedule — Protecting mother and baby from Tetanus, Diphtheria & Infections"
                        },
                        fontSize = 12.sp,
                        color = MaternalColors.TextSecondary
                    )
                }
            }

            // Status Overview
            if (immunizationStatus != null) {
                val status = immunizationStatus!!
                val isFullyProtected = status.overallCompliance == "fully_protected"
                val hasOverdue = status.overallCompliance == "action_needed"

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            isFullyProtected -> MaternalColors.StatusRoutineContainer
                            hasOverdue -> MaternalColors.StatusCriticalContainer
                            else -> MaternalColors.StatusUrgentContainer
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isFullyProtected) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (isFullyProtected) MaternalColors.StatusRoutine else if (hasOverdue) MaternalColors.StatusCritical else MaternalColors.StatusUrgent
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "UIP Compliance: ${status.overallCompliance.replace('_', ' ').uppercase()}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (isFullyProtected) MaternalColors.StatusRoutine else if (hasOverdue) MaternalColors.StatusCritical else MaternalColors.StatusUrgent
                            )
                        }
                        if (status.gestationalAgeWeeks != null) {
                            Text(
                                text = "Current Gestational Age: ${status.gestationalAgeWeeks} weeks",
                                fontSize = 12.sp,
                                color = MaternalColors.TextSecondary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                // ── SECTION 1: MATERNAL UIP IMMUNIZATION ─────────────────────
                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaternalColors.StatusRoutine, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Universal Immunization Programme (UIP)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = themePrimary
                            )
                        }

                        val uipList = if (status.uipDoses.isNotEmpty()) status.uipDoses else status.doses.filter { it.isUip }
                        uipList.forEach { dose ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${dose.vaccineName} (Dose ${dose.doseNumber})",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                    if (dose.administrationDate != null) {
                                        Text(
                                            text = "Administered: ${dose.administrationDate}",
                                            fontSize = 11.sp,
                                            color = MaternalColors.TextSecondary
                                        )
                                    }
                                }
                                Text(
                                    text = dose.statusLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (dose.status == "completed") MaternalColors.StatusRoutine else MaternalColors.StatusCritical
                                )
                            }
                        }
                    }
                }

                // ── SECTION 2: ADDITIONAL MATERNAL VACCINES ──────────────────
                val addlList = status.additionalVaccines
                if (addlList.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(2.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = themePrimary, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Additional Maternal Protections",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = themePrimary
                                )
                            }

                            addlList.forEach { dose ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = dose.vaccineName,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = dose.statusLabel,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (dose.status == "completed") MaternalColors.StatusRoutine else MaternalColors.StatusTimely
                                        )
                                    }
                                    if (dose.eligibilityWindow != null) {
                                        Text(
                                            text = "Window: ${dose.eligibilityWindow}",
                                            fontSize = 11.sp,
                                            color = MaternalColors.TextSecondary
                                        )
                                    }
                                    if (dose.seasonLabel != null) {
                                        Text(
                                            text = "Season: ${dose.seasonLabel}",
                                            fontSize = 11.sp,
                                            color = MaternalColors.TextSecondary
                                        )
                                    }
                                    if (dose.actionRequired != null) {
                                        Text(
                                            text = "Action: ${dose.actionRequired}",
                                            fontSize = 11.sp,
                                            color = MaternalColors.TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ── SECTION 3: MATERNAL SCREENING & PROTECTION REVIEW ────────
                val screenings = status.screeningRecords
                val tetanusReview = status.tetanusProtectionReview

                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DateRange, contentDescription = null, tint = themePrimary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Maternal Screening & Protection Review",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = themePrimary
                            )
                        }

                        // HBsAg Status
                        screenings.forEach { sc ->
                            val isPos = sc.screeningResult == "positive"
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${sc.screeningType} Screening:",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = sc.statusLabel,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPos) MaternalColors.StatusCritical else if (sc.screeningResult == "negative") MaternalColors.StatusRoutine else MaternalColors.StatusUrgent
                                    )
                                }

                                if (isPos) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Card(
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaternalColors.StatusCriticalContainer),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "HBsAg POSITIVE — URGENT CLINICAL ACTION",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = MaternalColors.StatusCritical
                                            )
                                            Text(
                                                text = sc.deliveryFacilityReminder ?: "Alert delivery facility: newborn requires Hepatitis B birth vaccine and HBIG immunoglobulin within 12 hours of delivery.",
                                                fontSize = 11.sp,
                                                color = MaternalColors.TextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Tetanus Review Status
                        if (tetanusReview != null) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            Text(
                                text = "Tetanus Protection Review:",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = tetanusReview.reviewSummary,
                                fontSize = 12.sp,
                                color = MaternalColors.TextSecondary
                            )
                            if (tetanusReview.clinicianReviewRequired) {
                                Text(
                                    text = "Clinician review recommended",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaternalColors.StatusCritical
                                )
                            }
                        }
                    }
                }

                // Action Checklist
                if (status.ashaActionChecklist.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("ASHA Immunization Checklist:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            status.ashaActionChecklist.forEach { act ->
                                Text("• $act", fontSize = 13.sp, color = MaternalColors.TextPrimary, modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }
                    }
                }
            }

            // Form Selection Tabs: Vaccine vs Screening
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { activeFormTab = 0 },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeFormTab == 0) themePrimary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (activeFormTab == 0) Color.White else MaternalColors.TextPrimary
                    )
                ) {
                    Text("Record Vaccine", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { activeFormTab = 1 },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeFormTab == 1) themePrimary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (activeFormTab == 1) Color.White else MaternalColors.TextPrimary
                    )
                ) {
                    Text("Record Screening", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // ── FORM A: RECORD VACCINE DOSE ──────────────────────────────────
            if (activeFormTab == 0) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Record Administered Vaccine Dose", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = themePrimary)

                        // Vaccine Selector Buttons
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Td-1", "Td-2", "Td-Booster", "Tdap", "Influenza").forEach { vName ->
                                val isSel = selectedVaccine == vName
                                OutlinedButton(
                                    onClick = {
                                        selectedVaccine = vName
                                        doseNumber = if (vName == "Td-2") "2" else "1"
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 6.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSel) themePrimary else Color.Transparent,
                                        contentColor = if (isSel) Color.White else MaternalColors.TextPrimary
                                    )
                                ) {
                                    Text(vName, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }

                        if (selectedVaccine == "Influenza") {
                            OutlinedTextField(
                                value = seasonLabel,
                                onValueChange = { seasonLabel = it },
                                label = { Text("Influenza Season (e.g. 2024-2025)") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        OutlinedTextField(
                            value = administrationDate,
                            onValueChange = { administrationDate = it },
                            label = { Text("Date of Administration (YYYY-MM-DD)") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Physical MCP Card Verified", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("Verified on mother's physical card or register", fontSize = 12.sp, color = MaternalColors.TextSecondary)
                            }
                            Switch(
                                checked = cardVerified,
                                onCheckedChange = { cardVerified = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = themePrimary,
                                    checkedTrackColor = themePrimary.copy(alpha = 0.3f)
                                )
                            )
                        }

                        PrimaryPillButton(
                            text = if (isLoading) "Saving..." else "Save Immunization Record",
                            onClick = {
                                coroutineScope.launch {
                                    val bId = backendPatientId ?: Graph.patientRepository.getOrRegisterBackendPatient(patientId)
                                    backendPatientId = bId
                                    if (bId == null) {
                                        Toast.makeText(context, "Patient not registered with cloud server. Connect to internet to sync.", Toast.LENGTH_LONG).show()
                                        return@launch
                                    }
                                    val category = if (selectedVaccine.startsWith("Td-")) "uip_maternal" else "additional_maternal"
                                    val req = CreateImmunizationRecordDto(
                                        patientId = bId,
                                        vaccineName = selectedVaccine,
                                        doseNumber = doseNumber.toIntOrNull() ?: 1,
                                        status = "completed",
                                        administrationDate = administrationDate.trim(),
                                        confirmationSource = if (cardVerified) "mcp_card" else "verbal_recall",
                                        cardVerified = cardVerified,
                                        category = category,
                                        seasonLabel = if (selectedVaccine == "Influenza") seasonLabel.trim() else null
                                    )
                                    healthViewModel.recordVaccination(req) { success ->
                                        if (success) {
                                            Toast.makeText(context, "$selectedVaccine recorded successfully", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            },
                            enabled = !isLoading,
                            isLoading = isLoading,
                            containerColor = themePrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // ── FORM B: RECORD MATERNAL SCREENING ────────────────────────────
            if (activeFormTab == 1) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Record Maternal Screening (HBsAg)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = themePrimary)

                        Text("Screening Result:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("negative", "positive", "inconclusive", "pending").forEach { res ->
                                val isSel = screeningResult == res
                                OutlinedButton(
                                    onClick = {
                                        screeningResult = res
                                        if (res == "positive" && referralStatus == "not_required") {
                                            referralStatus = "referred"
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 6.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSel) {
                                            if (res == "positive") MaternalColors.StatusCritical else themePrimary
                                        } else Color.Transparent,
                                        contentColor = if (isSel) Color.White else MaternalColors.TextPrimary
                                    )
                                ) {
                                    Text(res.replaceFirstChar { it.uppercase() }, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }

                        Text("Referral Status:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("not_required", "referred", "completed").forEach { ref ->
                                val isSel = referralStatus == ref
                                OutlinedButton(
                                    onClick = { referralStatus = ref },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 6.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSel) themePrimary else Color.Transparent,
                                        contentColor = if (isSel) Color.White else MaternalColors.TextPrimary
                                    )
                                ) {
                                    Text(ref.replace('_', ' ').replaceFirstChar { it.uppercase() }, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = screeningDate,
                            onValueChange = { screeningDate = it },
                            label = { Text("Date of Screening (YYYY-MM-DD)") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = followUpNotes,
                            onValueChange = { followUpNotes = it },
                            label = { Text("Clinical Notes / Facility Details") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Lab / MCP Card Documented", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("Verified via laboratory report or card", fontSize = 12.sp, color = MaternalColors.TextSecondary)
                            }
                            Switch(
                                checked = screeningCardVerified,
                                onCheckedChange = { screeningCardVerified = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = themePrimary,
                                    checkedTrackColor = themePrimary.copy(alpha = 0.3f)
                                )
                            )
                        }

                        PrimaryPillButton(
                            text = if (isLoading) "Saving..." else "Save Screening Record",
                            onClick = {
                                coroutineScope.launch {
                                    val bId = backendPatientId ?: Graph.patientRepository.getOrRegisterBackendPatient(patientId)
                                    backendPatientId = bId
                                    if (bId == null) {
                                        Toast.makeText(context, "Patient not registered with cloud server. Connect to internet to sync.", Toast.LENGTH_LONG).show()
                                        return@launch
                                    }
                                    val req = CreateMaternalScreeningDto(
                                        patientId = bId,
                                        screeningType = screeningType,
                                        screeningDate = screeningDate.trim(),
                                        screeningStatus = "completed",
                                        screeningResult = screeningResult,
                                        verificationSource = if (screeningCardVerified) "mcp_card" else "verbal_recall",
                                        referralStatus = referralStatus,
                                        followUpNotes = followUpNotes.ifBlank { null },
                                        clinicalConcernReported = (screeningResult == "positive")
                                    )
                                    healthViewModel.recordMaternalScreening(req) { success ->
                                        if (success) {
                                            Toast.makeText(context, "HBsAg screening recorded successfully", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            },
                            enabled = !isLoading,
                            isLoading = isLoading,
                            containerColor = themePrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
