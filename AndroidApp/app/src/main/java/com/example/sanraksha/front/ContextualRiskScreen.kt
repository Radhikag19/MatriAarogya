package com.example.sanraksha.front

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.sanraksha.*
import com.example.sanraksha.ui.components.MatriTopAppBar
import com.example.sanraksha.ui.components.PrimaryPillButton
import com.example.sanraksha.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContextualRiskScreen(
    patientId: Long,
    phqScores: Map<String, Int>,
    navController: NavHostController,
    healthViewModel: HealthViewModel = viewModel(),
    patientViewModel: PatientViewModel = viewModel(),
    vitalsViewModel: VitalsViewModel = viewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val patient by patientViewModel.getAPatientById(patientId).collectAsState(initial = null)
    val vitalsList by vitalsViewModel.getVitalsByPatientId(patientId).collectAsState(initial = emptyList())
    val isLoading by healthViewModel.isLoading.collectAsState()
    val errorMsg by healthViewModel.errorMessage.collectAsState()
    val currentRole by UserProfileManager.currentRole.collectAsState()
    val isAsha = currentRole == UserRole.ASHA_WORKER
    val themePrimary = if (isAsha) MaternalColors.AshaPrimary else MaternalColors.MotherPrimary

    // Form inputs initialized with clinical human-readable defaults
    var femaleEducation by remember { mutableStateOf("Secondary") }
    var husbandEducation by remember { mutableStateOf("Secondary") }
    var workingStatus by remember { mutableStateOf("Housewife") }
    var previousMiscarriage by remember { mutableStateOf("No") }
    var sufficientMoney by remember { mutableStateOf("Yes") }
    var familySystem by remember { mutableStateOf("Nuclear") }
    var malePreference by remember { mutableStateOf("No") }
    var relationshipMil by remember { mutableStateOf("Good") }
    var gravida by remember { mutableStateOf("Primigravida") }
    var physicalHealth by remember { mutableStateOf("Good") }
    var appearanceAcceptance by remember { mutableStateOf("Satisfied") }

    var gestationalAgeWeeks by remember { mutableStateOf(patient?.pregnancyWeek?.toString() ?: "20") }
    var motherAgeText by remember { mutableStateOf("") }
    var numSons by remember { mutableStateOf("0") }
    var numDaughters by remember { mutableStateOf("0") }
    var isPostpartum by remember { mutableStateOf(false) }

    LaunchedEffect(patient) {
        if (patient != null && patient!!.pregnancyWeek > 0) {
            gestationalAgeWeeks = patient!!.pregnancyWeek.toString()
        }
    }

    LaunchedEffect(vitalsList) {
        val lastAge = vitalsList.lastOrNull()?.Age
        if (lastAge != null && lastAge > 0 && motherAgeText.isBlank()) {
            motherAgeText = lastAge.toString()
        }
    }

    LaunchedEffect(errorMsg) {
        errorMsg?.let {
            Toast.makeText(context, "Error: $it", Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = {
            MatriTopAppBar(
                title = "Psychosocial Context",
                subtitle = "Baseline Vulnerability Assessment",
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
            // Scientific methodology banner
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = themePrimary.copy(alpha = 0.08f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = themePrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "This psychosocial context is evaluated by the clinical risk model to estimate baseline vulnerability without symptom label leakage.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaternalColors.TextPrimary
                    )
                }
            }

            // Postpartum toggle
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Postpartum Follow-up Visit",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isPostpartum) "Patient has delivered (Postpartum status)" else "Patient is currently pregnant",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaternalColors.TextSecondary
                        )
                    }
                    Switch(
                        checked = isPostpartum,
                        onCheckedChange = { isPostpartum = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = themePrimary,
                            checkedTrackColor = themePrimary.copy(alpha = 0.3f)
                        )
                    )
                }
            }

            if (!isPostpartum) {
                OutlinedTextField(
                    value = gestationalAgeWeeks,
                    onValueChange = { gestationalAgeWeeks = it },
                    label = { Text("Gestational Age (weeks)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            OutlinedTextField(
                value = motherAgeText,
                onValueChange = { motherAgeText = it },
                label = { Text("Mother's Age (years, optional)") },
                placeholder = { Text("e.g. 25 (leave blank to use vitals age)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Psychosocial categorical features
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Family & Social Determinants",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = themePrimary
                    )

                    ContextDropdownField("Female Education", listOf("Illiterate", "Primary", "Secondary", "Higher Secondary", "Graduate or Higher", "Not Disclosed / Skip"), femaleEducation) { femaleEducation = it }
                    ContextDropdownField("Husband Education", listOf("Illiterate", "Primary", "Secondary", "Higher Secondary", "Graduate or Higher", "Not Disclosed / Skip"), husbandEducation) { husbandEducation = it }
                    ContextDropdownField("Working Status", listOf("Housewife", "Employed", "Self-employed", "Unemployed", "Not Disclosed / Skip"), workingStatus) { workingStatus = it }
                    ContextDropdownField("Financial Sufficiency for Basic Needs", listOf("Yes", "No", "Not Disclosed / Skip"), sufficientMoney) { sufficientMoney = it }
                    ContextDropdownField("Family System", listOf("Nuclear", "Joint", "Not Disclosed / Skip"), familySystem) { familySystem = it }
                    ContextDropdownField("Male Gender Preference Pressure", listOf("No", "Yes", "Not Disclosed / Skip"), malePreference) { malePreference = it }
                    ContextDropdownField("Relationship with Mother-in-Law", listOf("Good", "Fair", "Poor", "Not applicable", "Not Disclosed / Skip"), relationshipMil) { relationshipMil = it }
                    ContextDropdownField("Previous Miscarriage", listOf("No", "Yes", "Not Disclosed / Skip"), previousMiscarriage) { previousMiscarriage = it }
                    ContextDropdownField("Gravida Status", listOf("Primigravida", "Multigravida", "Not Disclosed / Skip"), gravida) { gravida = it }
                    ContextDropdownField("Perceived Physical Health", listOf("Good", "Fair", "Poor", "Not Disclosed / Skip"), physicalHealth) { physicalHealth = it }
                    ContextDropdownField("Appearance Acceptance", listOf("Satisfied", "Neutral", "Dissatisfied", "Not Disclosed / Skip"), appearanceAcceptance) { appearanceAcceptance = it }
                }
            }

            // Children counters
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = numSons,
                    onValueChange = { numSons = it },
                    label = { Text("No. of Sons (optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = numDaughters,
                    onValueChange = { numDaughters = it },
                    label = { Text("No. of Daughters (optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Primary Pill Button: Submit assessment
            PrimaryPillButton(
                text = if (isLoading) "Evaluating Risk..." else "Evaluate & Save Assessment",
                onClick = {
                    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                    val ga = if (!isPostpartum) gestationalAgeWeeks.toIntOrNull() else null
                    val deliveryDate = if (isPostpartum) today else null
                    val sons = numSons.toIntOrNull()
                    val daughters = numDaughters.toIntOrNull()
                    val patientAge: Float? = motherAgeText.toFloatOrNull() ?: vitalsList.lastOrNull()?.Age?.takeIf { it > 0 }?.toFloat()

                    val contextValues = mutableMapOf<String, Any>()
                    fun putIfDisclosed(key: String, value: String) {
                        if (value != "Not Disclosed / Skip") {
                            contextValues[key] = value
                        }
                    }
                    putIfDisclosed("Female Education", femaleEducation)
                    putIfDisclosed("Husband Education", husbandEducation)
                    putIfDisclosed("Working Status", workingStatus)
                    putIfDisclosed("Previous Miscarriage", previousMiscarriage)
                    putIfDisclosed("Sufficient Money for Basic Needs", sufficientMoney)
                    putIfDisclosed("Family System", familySystem)
                    putIfDisclosed("Male Gender Preference", malePreference)
                    putIfDisclosed("Relationship with Mother in-law", relationshipMil)
                    putIfDisclosed("Gravida", gravida)
                    putIfDisclosed("Physical Health ", physicalHealth)
                    putIfDisclosed("Current Appereance Acceptance", appearanceAcceptance)

                    if (ga != null) contextValues["Gestational Age"] = ga
                    if (sons != null) contextValues["Number of sons "] = sons
                    if (daughters != null) contextValues["Number of daughters"] = daughters
                    if (sons != null && daughters != null) {
                        contextValues["Total Number of Children"] = sons + daughters
                    }

                    val latestVitals = vitalsList.lastOrNull()
                    val vitalsDto = if (latestVitals != null) {
                        MentalHealthVitalsDto(
                            systolicBp = latestVitals.Systolic_BP,
                            diastolicBp = latestVitals.Diastolic,
                            bloodSugar = latestVitals.BS,
                            bmi = latestVitals.BMI,
                            heartRate = latestVitals.Heart_Rate,
                            bodyTemp = latestVitals.Body_Temp,
                            previousComplications = latestVitals.Previous_Complications,
                            preexistingDiabetes = latestVitals.Preexisting_Diabetes,
                            gestationalDiabetes = latestVitals.Gestational_Diabetes
                        )
                    } else null

                    val req = CreateMentalHealthVisitRequest(
                        visitDate = today,
                        gestationalAge = ga,
                        deliveryDate = deliveryDate,
                        visitType = if (isPostpartum) "postpartum_followup" else "prenatal",
                        vitals = vitalsDto,
                        phq9ItemScores = phqScores,
                        context = MentalHealthContextDto(values = contextValues, age = patientAge)
                    )

                    coroutineScope.launch {
                        val backendId = Graph.patientRepository.getOrRegisterBackendPatient(patientId)
                        if (backendId == null) {
                            Toast.makeText(context, "Patient not registered with server. Please connect to internet to sync patient record.", Toast.LENGTH_LONG).show()
                            return@launch
                        }
                        healthViewModel.submitMentalHealthVisit(backendId, req) { res ->
                            if (res != null) {
                                navController.navigate(Screens.MentalHealthResult.passId(patientId))
                            }
                        }
                    }
                },
                enabled = !isLoading,
                isLoading = isLoading,
                containerColor = themePrimary,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContextDropdownField(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selected,
                onValueChange = {},
                readOnly = true,
                label = { Text(label) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onSelect(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
