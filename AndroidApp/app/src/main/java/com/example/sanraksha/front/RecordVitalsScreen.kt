package com.example.sanraksha.front

import android.app.DatePickerDialog
import android.content.Intent
import android.speech.RecognizerIntent
import android.util.Log
import android.widget.DatePicker
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.sanraksha.*
import com.example.sanraksha.R
import com.example.sanraksha.ui.components.ClinicalAlertCard
import com.example.sanraksha.ui.components.ClinicalUrgencyTier
import com.example.sanraksha.ui.components.PrimaryPillButton
import com.example.sanraksha.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordVitalsScreen(
    patientId: Long,
    navController: NavHostController,
    vitalsViewModel: VitalsViewModel = viewModel(),
    healthViewModel: HealthViewModel = viewModel(),
    patientViewModel: PatientViewModel = viewModel()
) {
    val patient by patientViewModel.getAPatientById(patientId).collectAsState(initial = null)
    val context = LocalContext.current

    val connectivityObserver = remember {
        AndroidConnectivityObserver(context.applicationContext)
    }
    val connectivityViewModel: ConnectivityVIewModel = viewModel(
        factory = ConnectivityViewModelFactory(connectivityObserver)
    )
    val isConnected by connectivityViewModel.isConnected.collectAsState()

    var date by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var systolicBP by remember { mutableStateOf("") }
    var diastolic by remember { mutableStateOf("") }
    var bs by remember { mutableStateOf("") }
    var bodyTemp by remember { mutableStateOf("") }
    var bmi by remember { mutableStateOf("") }
    var heartRate by remember { mutableStateOf("") }
    var transcript by remember { mutableStateOf("") }
    var transcriptStatus by remember { mutableStateOf("Speak or paste a transcript to auto-fill fields") }

    var previousComplications by remember { mutableStateOf<Int?>(null) }
    var preexistingDiabetes by remember { mutableStateOf<Int?>(null) }
    var gestationalDiabetes by remember { mutableStateOf<Int?>(null) }
    var mentalHealth by remember { mutableStateOf<Int?>(null) }

    var isMoreVitalsExpanded by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    var showResultDialog by remember { mutableStateOf(false) }
    var dialogRiskLabel by remember { mutableStateOf("Low Risk") }
    var dialogIsHighRisk by remember { mutableStateOf(false) }
    var dialogFactors by remember { mutableStateOf<List<String>>(emptyList()) }
    var dialogActions by remember { mutableStateOf<List<String>>(emptyList()) }
    var isSubmitting by remember { mutableStateOf(false) }

    val calendar = Calendar.getInstance()
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _: DatePicker, selectedYear: Int, selectedMonth: Int, selectedDay: Int ->
                date = String.format(Locale.US, "%02d-%02d-%04d", selectedDay, selectedMonth + 1, selectedYear)
            },
            year, month, day
        )
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                .orEmpty()

            if (spokenText.isNotBlank()) {
                transcript = spokenText
                transcriptStatus = "Transcript captured. Tap Auto-fill below to populate fields."
            } else {
                transcriptStatus = "No speech recognized. Try again."
            }
        } else {
            transcriptStatus = "Speech capture cancelled."
        }
    }

    fun applyTranscriptToFields() {
        if (transcript.isBlank()) {
            transcriptStatus = "Enter or record a transcript first."
            return
        }

        val parsed = parseVoiceTranscript(transcript)
        parsed.age?.let { age = it.toString() }
        parsed.systolicBp?.let { systolicBP = it.toString() }
        parsed.diastolicBp?.let { diastolic = it.toString() }
        parsed.bloodSugar?.let { bs = it.toString() }
        parsed.bmi?.let { bmi = it.toString() }
        parsed.bodyTemp?.let { bodyTemp = it.toString() }
        parsed.heartRate?.let { heartRate = it.toString() }
        parsed.previousComplications?.let { previousComplications = it }
        parsed.preexistingDiabetes?.let { preexistingDiabetes = it }
        parsed.gestationalDiabetes?.let { gestationalDiabetes = it }
        parsed.mentalHealth?.let { mentalHealth = it }

        transcriptStatus = "Auto-filled fields from transcript. Review the form before saving."
    }

    val currentRole by UserProfileManager.currentRole.collectAsState()
    val isAsha = currentRole == UserRole.ASHA_WORKER
    val themePrimary = if (isAsha) MaternalColors.AshaPrimary else MaternalColors.MotherPrimary

    // Calculate trimester and ANC visit badge
    val pregnancyWeek = patient?.pregnancyWeek ?: 28
    val trimesterText = when {
        pregnancyWeek <= 12 -> "1st Trimester"
        pregnancyWeek <= 27 -> "2nd Trimester"
        else -> "3rd Trimester"
    }
    val ancStageBadge = when {
        pregnancyWeek <= 12 -> "ANC-1"
        pregnancyWeek <= 26 -> "ANC-2"
        pregnancyWeek <= 34 -> "ANC-3"
        else -> "ANC-4"
    }

    // BP status assessment for badge
    val sysVal = systolicBP.toFloatOrNull()
    val diaVal = diastolic.toFloatOrNull()
    val bpStatus = when {
        sysVal == null || diaVal == null -> null
        sysVal >= 140f || diaVal >= 90f -> "High BP" to MaternalColors.StatusCritical
        sysVal < 90f || diaVal < 60f -> "Low BP" to MaternalColors.StatusUrgent
        else -> "Normal" to MaternalColors.StatusRoutine
    }

    fun validateAndSubmit() {
        val ageVal = age.toIntOrNull() ?: 0
        val sys = systolicBP.toFloatOrNull() ?: 0f
        val dia = diastolic.toFloatOrNull() ?: 0f
        val bsVal = bs.toFloatOrNull() ?: 0f
        val tempVal = bodyTemp.toFloatOrNull() ?: 0f
        val bmiVal = bmi.toFloatOrNull() ?: 0f
        val hrVal = heartRate.toFloatOrNull() ?: 0f

        val missingFields = mutableListOf<String>()
        if (ageVal <= 0) missingFields.add("Age")
        if (sys <= 0f) missingFields.add("Systolic BP")
        if (dia <= 0f) missingFields.add("Diastolic BP")
        if (bsVal < 30f || bsVal > 500f) missingFields.add("Blood Sugar (must be between 30 and 500 mg/dL)")
        if (tempVal <= 0f) missingFields.add("Body Temp")
        if (bmiVal <= 0f) missingFields.add("BMI")
        if (hrVal <= 0f) missingFields.add("Heart Rate")

        if (missingFields.isNotEmpty()) {
            validationError = "Please enter valid measurements for: ${missingFields.joinToString(", ")}"
            // Auto-expand accordion if missing fields are inside it
            if (missingFields.contains("Age") || missingFields.any { it.contains("Blood Sugar") } || missingFields.contains("Body Temp")) {
                isMoreVitalsExpanded = true
            }
            Toast.makeText(context, "Required vitals missing or invalid (*). Complete all fields before risk prediction.", Toast.LENGTH_LONG).show()
            return
        }

        validationError = null
        isSubmitting = true
        val finalDate = if (date.isNotBlank()) date else SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Calendar.getInstance().time)

        // 1. Point-of-Care TFLite local inference (continuous probability & binary class)
        val input = riskInput(
            Age = ageVal,
            Systolic_BP = sys.toInt(),
            Diastolic = dia.toInt(),
            BS = bsVal,
            Body_Temp = tempVal,
            BMI = bmiVal,
            Previous_Complications = previousComplications ?: 0,
            Preexisting_Diabetes = preexistingDiabetes ?: 0,
            Gestational_Diabetes = gestationalDiabetes ?: 0,
            Mental_Health = mentalHealth ?: 0,
            Heart_Rate = hrVal.toInt()
        )
        val inputforMlModel = ImprovedDataStandardization(input)
        Log.d("PRED_DEBUG", "TFLite input vector: ${inputforMlModel.joinToString()}")
        val predictor = RiskPredictor(context)
        val prediction = try {
            predictor.predict(inputforMlModel)
        } catch (e: Exception) {
            Log.e("PRED_DEBUG", "TFLite prediction failed", e)
            Float.NaN
        }
        val (finalRisk, finalProb) = PhysicalVitalsGuidance.calculateClinicalRisk(
            sys = sys,
            dia = dia,
            bs = bsVal,
            bmi = bmiVal,
            prevComp = previousComplications ?: 0,
            preDiabetes = preexistingDiabetes ?: 0,
            gestDiabetes = gestationalDiabetes ?: 0,
            mentalHealth = mentalHealth ?: 0,
            heartRate = hrVal,
            rawModelProbability = prediction
        )
        val intPrediction = finalRisk
        val isHigh = intPrediction == 1
        val continuousProbability: Float? = finalProb

        // 2. Generate stable client-generated UUIDv4
        val assessmentUuid = java.util.UUID.randomUUID().toString()

        // 3. Mandatory local-first persistence in Room before any network call
        val vitals = Vitals(
            patientId = patientId,
            date = finalDate,
            Age = ageVal,
            Systolic_BP = sys,
            Diastolic = dia,
            BS = bsVal,
            Body_Temp = tempVal,
            BMI = bmiVal,
            Heart_Rate = hrVal,
            Previous_Complications = previousComplications ?: 0,
            Preexisting_Diabetes = preexistingDiabetes ?: 0,
            Gestational_Diabetes = gestationalDiabetes ?: 0,
            Mental_Health = mentalHealth ?: 0,
            predictedRisk = intPrediction,
            predictedRiskLabel = if (isHigh) "High Risk" else "Low Risk",
            assessmentUuid = assessmentUuid,
            backendPatientId = patient?.backendPatientId,
            riskProbability = continuousProbability,
            syncStatus = "PENDING",
            syncedAt = null
        )

        vitalsViewModel.insertVitals(vitals)

        val week = getWeek(startDateStr = patient?.lastCheckup ?: "", endDateStr = finalDate)
        val finalweek = (patient?.pregnancyWeek ?: 0) + week

        patient?.let { existing ->
            patientViewModel.updatePatient(
                patient = existing.copy(
                    pregnancyWeek = finalweek,
                    lastCheckup = finalDate
                )
            )
        }

        // 4. Trigger WorkManager physical assessment synchronization
        try {
            com.example.sanraksha.VitalsSyncWorker.enqueueImmediate(context)
        } catch (e: Exception) {
            Log.w("VitalsSync", "WorkManager enqueue failed: ${e.message}")
        }

        // 5. Evaluate clinical guidance for frontline ASHA workers
        val (evalFactors, evalActions) = PhysicalVitalsGuidance.evaluateFactorsAndActions(
            sys = sys,
            dia = dia,
            bs = bsVal,
            bmi = bmiVal,
            prevComp = previousComplications ?: 0,
            preDiabetes = preexistingDiabetes ?: 0,
            gestDiabetes = gestationalDiabetes ?: 0,
            mentalHealth = mentalHealth ?: 0,
            isHighRisk = isHigh,
            age = ageVal,
            heartRate = hrVal
        )
        dialogRiskLabel = if (isHigh) "High Risk" else "Low Risk"
        dialogIsHighRisk = isHigh
        dialogFactors = evalFactors
        dialogActions = evalActions
        isSubmitting = false
        showResultDialog = true
    }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = patient?.name ?: "Record Patient Vitals",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Week $pregnancyWeek • $trimesterText",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // ANC stage badge
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = themePrimary.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = ancStageBadge,
                            color = themePrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // 1. Voice Note / Tap to Speak Vitals Card (Stitch reference matching)
            Card(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, themePrimary),
                colors = CardDefaults.cardColors(containerColor = themePrimary.copy(alpha = 0.05f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak the vitals for this patient")
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                        }
                        speechLauncher.launch(intent)
                    }
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(themePrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_mic_24),
                                contentDescription = "Microphone",
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Tap to Speak Vitals",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = themePrimary
                            )
                            Text(
                                text = "Speak to auto-fill vitals in English or your language",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (transcript.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "\"$transcript\"",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            OutlinedButton(
                                onClick = { applyTranscriptToFields() },
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text("Auto-fill Fields", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // 2. Blood Pressure (BP) Card (2-column layout with status badge)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.Favorite,
                                contentDescription = null,
                                tint = themePrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Blood Pressure (BP)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (bpStatus != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = bpStatus.second.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = bpStatus.first,
                                    color = bpStatus.second,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Systolic (Top)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Systolic (Top)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                Text(" *", color = MaternalColors.StatusCritical, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = systolicBP,
                                onValueChange = { systolicBP = it },
                                placeholder = { Text("120") },
                                trailingIcon = { Text("mmHg", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(end = 8.dp)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }

                        // Diastolic (Bottom)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Diastolic (Bottom)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                Text(" *", color = MaternalColors.StatusCritical, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = diastolic,
                                onValueChange = { diastolic = it },
                                placeholder = { Text("80") },
                                trailingIcon = { Text("mmHg", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(end = 8.dp)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                    }
                }
            }

            // 3. Weight/BMI & Resting Heart Rate Cards (side-by-side)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Weight / BMI Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.baseline_monitor_weight_24),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text("BMI", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(" *", color = MaternalColors.StatusCritical, fontWeight = FontWeight.Bold)
                        }
                        OutlinedTextField(
                            value = bmi,
                            onValueChange = { bmi = it },
                            placeholder = { Text("22.5") },
                            trailingIcon = { Text("kg/m²", fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(end = 6.dp)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }

                // Heart Rate Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                tint = themePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text("Heart Rate", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(" *", color = MaternalColors.StatusCritical, fontWeight = FontWeight.Bold)
                        }
                        OutlinedTextField(
                            value = heartRate,
                            onValueChange = { heartRate = it },
                            placeholder = { Text("76") },
                            trailingIcon = { Text("bpm", fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(end = 6.dp)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            }

            // 4. Accordion: More Vitals (Blood Sugar, Temp, Age & Clinical Flags)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isMoreVitalsExpanded = !isMoreVitalsExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isMoreVitalsExpanded) Icons.Default.ArrowDropDown else Icons.Default.Info,
                                contentDescription = null,
                                tint = themePrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "More Vitals (Sugar, Temp & Risk Factors)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (isMoreVitalsExpanded) "Hide" else "Show",
                            color = themePrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }

                    AnimatedVisibility(
                        visible = isMoreVitalsExpanded,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(top = 16.dp)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Age
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Mother's Age", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                        Text(" *", color = MaternalColors.StatusCritical, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    OutlinedTextField(
                                        value = age,
                                        onValueChange = { age = it },
                                        placeholder = { Text("e.g. 25") },
                                        trailingIcon = { Text("yrs", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(end = 8.dp)) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true
                                    )
                                }

                                // Blood Sugar
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Blood Sugar", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                        Text(" *", color = MaternalColors.StatusCritical, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    OutlinedTextField(
                                        value = bs,
                                        onValueChange = { bs = it },
                                        placeholder = { Text("e.g. 100") },
                                        trailingIcon = { Text("mg/dL", fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(end = 6.dp)) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true
                                    )
                                }
                            }

                            // Body Temperature
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Body Temperature", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                    Text(" *", color = MaternalColors.StatusCritical, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = bodyTemp,
                                    onValueChange = { bodyTemp = it },
                                    placeholder = { Text("e.g. 98.6") },
                                    leadingIcon = {
                                        Image(
                                            painter = painterResource(id = R.drawable.baseline_device_thermostat_24),
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    trailingIcon = { Text("°F", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(end = 8.dp)) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                            Text("Clinical Risk Factors", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = themePrimary)

                            Dropdown("Previous Complications", previousComplications) { previousComplications = it }
                            Dropdown("Preexisting Diabetes", preexistingDiabetes) { preexistingDiabetes = it }
                            Dropdown("Gestational Diabetes", gestationalDiabetes) { gestationalDiabetes = it }
                            Dropdown("Mental Health Concerns", mentalHealth) { mentalHealth = it }
                        }
                    }
                }
            }

            // 5. Checkup Date Picker
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Checkup Date", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = if (date.isNotBlank()) date else SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Calendar.getInstance().time),
                    onValueChange = {},
                    leadingIcon = {
                        Image(
                            painter = painterResource(id = R.drawable.baseline_calendar_today_24),
                            contentDescription = "Checkup Date",
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { datePickerDialog.show() },
                    enabled = false,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
            }

            // Validation warning banner if present
            if (validationError != null) {
                ClinicalAlertCard(
                    urgencyTier = ClinicalUrgencyTier.ROUTINE,
                    triggerTitle = "Incomplete Vitals",
                    actionText = validationError ?: "",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Primary Pill Button: "Save Vitals & Predict Risk"
            PrimaryPillButton(
                text = if (isSubmitting) "Predicting Risk..." else "Save Vitals & Predict Risk",
                leadingIcon = Icons.Default.CheckCircle,
                onClick = { validateAndSubmit() },
                enabled = !isSubmitting,
                isLoading = isSubmitting,
                containerColor = themePrimary,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Risk Assessment Result Dialog (zero emojis, clinical design)
    if (showResultDialog) {
        AlertDialog(
            onDismissRequest = {
                showResultDialog = false
                navController.popBackStack()
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResultDialog = false
                        navController.popBackStack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (dialogIsHighRisk) MaternalColors.StatusCritical else MaternalColors.StatusRoutine
                    )
                ) {
                    Text("Acknowledge & Return to Patient", fontWeight = FontWeight.Bold)
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (dialogIsHighRisk) Icons.Default.Warning else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (dialogIsHighRisk) MaternalColors.StatusCritical else MaternalColors.StatusRoutine,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Vitals Risk Assessment",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (dialogIsHighRisk) MaternalColors.StatusCriticalContainer else MaternalColors.StatusRoutineContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Risk Level: $dialogRiskLabel",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = if (dialogIsHighRisk) MaternalColors.StatusCritical else MaternalColors.StatusRoutine
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaternalColors.StatusUrgentContainer
                            ) {
                                Text(
                                    text = "PENDING SYNC",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaternalColors.StatusUrgent,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Main Reasons / Contributing Factors:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (dialogFactors.isEmpty()) {
                        Text(
                            text = "• All recorded vitals look normal and healthy.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        dialogFactors.forEach { factor ->
                            Text(
                                text = "• $factor",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Actionable Steps for ASHA Worker:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (dialogIsHighRisk) MaternalColors.StatusCritical else MaternalColors.StatusRoutine
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    dialogActions.forEach { action ->
                        val cleanAction = action.removePrefix("🚨 ").removePrefix("⚠️ ").removePrefix("• ")
                        val isCritical = action.startsWith("🚨") || dialogIsHighRisk
                        val isWarning = action.startsWith("⚠️")
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = when {
                                    isCritical -> MaternalColors.StatusCriticalContainer
                                    isWarning -> MaternalColors.StatusUrgentContainer
                                    else -> MaternalColors.StatusRoutineContainer
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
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
                                    tint = when {
                                        isCritical -> MaternalColors.StatusCritical
                                        isWarning -> MaternalColors.StatusUrgent
                                        else -> MaternalColors.StatusRoutine
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = cleanAction,
                                    fontSize = 12.sp,
                                    fontWeight = if (isCritical || isWarning) FontWeight.SemiBold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Dropdown(
    label: String,
    selectedValue: Int?,
    onValueChange: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val options = listOf("No" to 0, "Yes" to 1)
    val selectedText = when (selectedValue) {
        1 -> "Yes"
        0 -> "No"
        else -> "No"
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedText,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { (text, value) ->
                DropdownMenuItem(
                    text = { Text(text) },
                    onClick = {
                        onValueChange(value)
                        expanded = false
                    }
                )
            }
        }
    }
}

fun getWeek(startDateStr: String, endDateStr: String): Int {
    val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
    val startDate = sdf.parse(startDateStr)
    val endDate = sdf.parse(endDateStr)
    if (startDate == null || endDate == null) {
        return 0
    }
    val difference = endDate.time - startDate.time
    return (difference / (1000 * 60 * 60 * 24 * 7)).toInt()
}
