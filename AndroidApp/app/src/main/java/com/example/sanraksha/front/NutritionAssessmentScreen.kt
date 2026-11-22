package com.example.sanraksha.front

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.ui.text.input.KeyboardType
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
fun NutritionAssessmentScreen(
    patientId: Long,
    navController: NavHostController,
    healthViewModel: HealthViewModel = viewModel(),
    patientViewModel: PatientViewModel = viewModel()
) {
    val patient by patientViewModel.getAPatientById(patientId).collectAsState(initial = null)
    val latestNutrition by healthViewModel.latestNutrition.collectAsState()
    val dietTextParseResult by healthViewModel.dietTextParseResult.collectAsState()
    val isLoading by healthViewModel.isLoading.collectAsState()
    val errorMessage by healthViewModel.errorMessage.collectAsState()
    val currentRole by UserProfileManager.currentRole.collectAsState()
    val isAsha = currentRole == UserRole.ASHA_WORKER
    val themePrimary = if (isAsha) MaternalColors.AshaPrimary else MaternalColors.MotherPrimary

    // Anthropometrics
    var heightCm by remember { mutableStateOf("155") }
    var weightKg by remember { mutableStateOf("54") }
    var preWeightKg by remember { mutableStateOf("50") }

    // 24-Hour Recall Meal Blocks (Breakfast, Lunch, Dinner, Others)
    var breakfastText by remember { mutableStateOf("2 parathas with chai") }
    var lunchText by remember { mutableStateOf("3 rotis, 1 katori dal, aloo sabzi and curd") }
    var dinnerText by remember { mutableStateOf("2 rotis with palak saag and dal") }
    var othersText by remember { mutableStateOf("1 glass milk and 1 banana") }
    var isAnalyzing by remember { mutableStateOf(false) }

    // Household context
    var foodInsecurity by remember { mutableStateOf(false) }
    var dietaryPattern by remember { mutableStateOf("vegetarian") }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var backendPatientId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(patientId) {
        val bId = Graph.patientRepository.getOrRegisterBackendPatient(patientId)
        backendPatientId = bId
        if (bId != null) {
            healthViewModel.fetchLatestNutrition(bId)
        }
        val initialBlocks = MealBlocksDto(
            breakfast = breakfastText,
            lunch = lunchText,
            dinner = dinnerText,
            others = othersText
        )
        healthViewModel.parseDietText(mealBlocks = initialBlocks)
    }

    Scaffold(
        topBar = {
            MatriTopAppBar(
                title = UserProfileManager.getNutritionScreenTitle(),
                subtitle = "ICMR-NIN Dietary Assessment",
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
            // Patient Header Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = themePrimary.copy(alpha = 0.08f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isAsha) "Mother: ${patient?.name ?: "ID #$patientId"}" else "My Nutrition Tracker • ${patient?.name ?: "Mother"}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaternalColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = UserProfileManager.getNutritionScreenSubtitle(),
                        fontSize = 13.sp,
                        color = MaternalColors.TextSecondary
                    )
                }
            }

            // Section 1: Anthropometrics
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
                    Text(
                        text = "1. Anthropometric Measurements",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = themePrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = heightCm,
                            onValueChange = { heightCm = it },
                            label = { Text("Height (cm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = weightKg,
                            onValueChange = { weightKg = it },
                            label = { Text("Current Wt (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = preWeightKg,
                        onValueChange = { preWeightKg = it },
                        label = { Text("Pre-pregnancy Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Section 2: 24-Hour Diet Intake by Meal Blocks (English only)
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
                    Column {
                        Text(
                            text = "2. 24-Hour Diet Intake by Meal Blocks",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = themePrimary
                        )
                        Text(
                            text = if (isAsha) "Enter what the mother ate in each meal freely:" else "Enter what you ate today in each meal:",
                            fontSize = 12.sp,
                            color = MaternalColors.TextSecondary
                        )
                    }

                    // Block 1: Breakfast
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Breakfast", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        OutlinedTextField(
                            value = breakfastText,
                            onValueChange = { breakfastText = it },
                            placeholder = { Text("e.g. 2 parathas with chai, poha, boiled eggs, idli") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            maxLines = 3,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Block 2: Lunch
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Lunch", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        OutlinedTextField(
                            value = lunchText,
                            onValueChange = { lunchText = it },
                            placeholder = { Text("e.g. 3 rotis, 1 bowl dal, mixed vegetable, rice, curd") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            maxLines = 3,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Block 3: Dinner
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Dinner", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        OutlinedTextField(
                            value = dinnerText,
                            onValueChange = { dinnerText = it },
                            placeholder = { Text("e.g. 2 rotis with spinach saag, dalia, cooked vegetables") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            maxLines = 3,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Block 4: Snacks / Others
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Snacks & Other Fluids", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        OutlinedTextField(
                            value = othersText,
                            onValueChange = { othersText = it },
                            placeholder = { Text("e.g. 1 glass milk, roasted chana, banana, tea, seasonal fruit") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            maxLines = 3,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Action Buttons: Analyze & Sample Presets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val hasAnyMeal = breakfastText.isNotBlank() || lunchText.isNotBlank() || dinnerText.isNotBlank() || othersText.isNotBlank()
                        Button(
                            onClick = {
                                if (hasAnyMeal) {
                                    isAnalyzing = true
                                    val currentBlocks = MealBlocksDto(
                                        breakfast = breakfastText.trim().ifEmpty { null },
                                        lunch = lunchText.trim().ifEmpty { null },
                                        dinner = dinnerText.trim().ifEmpty { null },
                                        others = othersText.trim().ifEmpty { null }
                                    )
                                    healthViewModel.parseDietText(mealBlocks = currentBlocks) {
                                        isAnalyzing = false
                                    }
                                }
                            },
                            modifier = Modifier.weight(1.3f),
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = themePrimary),
                            enabled = hasAnyMeal && !isAnalyzing
                        ) {
                            if (isAnalyzing) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Analyzing...", fontSize = 13.sp)
                            } else {
                                Text("Analyze Meals", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                breakfastText = "2 parathas with chai"
                                lunchText = "3 rotis, 1 katori dal, aloo sabzi and curd"
                                dinnerText = "2 phulki with palak saag and dal"
                                othersText = "1 glass milk and 1 banana"
                                val blocks = MealBlocksDto(breakfastText, lunchText, dinnerText, othersText)
                                healthViewModel.parseDietText(mealBlocks = blocks)
                            },
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Sample 1", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                breakfastText = "2 idlis with sambar and tea"
                                lunchText = "1 plate rice, dal, fish curry and cucumber salad"
                                dinnerText = "2 chapatis, mixed vegetables and curd"
                                othersText = "1 glass buttermilk and roasted peanuts"
                                val blocks = MealBlocksDto(breakfastText, lunchText, dinnerText, othersText)
                                healthViewModel.parseDietText(mealBlocks = blocks)
                            },
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Sample 2", fontSize = 12.sp)
                        }
                    }
                }
            }

            // Live Detected Foods Breakdown Card
            dietTextParseResult?.let { parseResult ->
                if (parseResult.foodSummary.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaternalColors.StatusRoutineContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaternalColors.StatusRoutine)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Identified Foods (${parseResult.itemsDetected.size} items detected):",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaternalColors.StatusRoutine
                                )
                            }

                            parseResult.foodSummary.forEach { summaryLine ->
                                Text(
                                    text = "• $summaryLine",
                                    fontSize = 13.sp,
                                    color = MaternalColors.TextPrimary,
                                    modifier = Modifier.padding(vertical = 1.dp)
                                )
                            }
                        }
                    }
                }

                // Automatic Nutrients Calculated Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = themePrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Auto-Calculated Nutrients (ICMR-NIN IFCT)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = themePrimary
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            NutrientStatPill(label = "Energy", value = "${parseResult.totalEnergyKcal.toInt()} kcal", isGood = parseResult.totalEnergyKcal >= 1800f)
                            NutrientStatPill(label = "Protein", value = "${"%.1f".format(parseResult.totalProteinG)} g", isGood = parseResult.totalProteinG >= 50f)
                            NutrientStatPill(label = "Carbs", value = "${parseResult.totalCarbohydratesG.toInt()} g", isGood = true)
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            NutrientStatPill(label = "Iron", value = "${"%.1f".format(parseResult.totalIronMg)} mg", isGood = parseResult.totalIronMg >= 20f)
                            NutrientStatPill(label = "Calcium", value = "${parseResult.totalCalciumMg.toInt()} mg", isGood = parseResult.totalCalciumMg >= 800f)
                            NutrientStatPill(label = "Folate", value = "${parseResult.totalFolateMcg.toInt()} mcg", isGood = parseResult.totalFolateMcg >= 400f)
                        }
                    }
                }
            }

            // Section 3: Household Context
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "3. Household Nutrition & Affordability Context",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = themePrimary
                    )

                    Text("Dietary Pattern:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = dietaryPattern == "vegetarian",
                            onClick = { dietaryPattern = "vegetarian" },
                            label = { Text("Vegetarian") }
                        )
                        FilterChip(
                            selected = dietaryPattern == "eggetarian",
                            onClick = { dietaryPattern = "eggetarian" },
                            label = { Text("Eggetarian") }
                        )
                        FilterChip(
                            selected = dietaryPattern == "non_vegetarian",
                            onClick = { dietaryPattern = "non_vegetarian" },
                            label = { Text("Non-Veg") }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Food Affordability / Access Difficulty", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("Family struggles with regular nutritious food access", fontSize = 12.sp, color = MaternalColors.TextSecondary)
                        }
                        Switch(
                            checked = foodInsecurity,
                            onCheckedChange = { foodInsecurity = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = themePrimary,
                                checkedTrackColor = themePrimary.copy(alpha = 0.3f)
                            )
                        )
                    }
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage ?: "",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            // Submit Button
            val hasMealInput = breakfastText.isNotBlank() || lunchText.isNotBlank() || dinnerText.isNotBlank() || othersText.isNotBlank()
            PrimaryPillButton(
                text = if (isLoading) "Evaluating..." else "Evaluate Nutrition & Compare ICMR-NIN",
                onClick = {
                    val mealBlocks = MealBlocksDto(
                        breakfast = breakfastText.trim().ifEmpty { null },
                        lunch = lunchText.trim().ifEmpty { null },
                        dinner = dinnerText.trim().ifEmpty { null },
                        others = othersText.trim().ifEmpty { null }
                    )
                    val combinedDietText = listOfNotNull(
                        breakfastText.trim().takeIf { it.isNotEmpty() }?.let { "Breakfast: $it" },
                        lunchText.trim().takeIf { it.isNotEmpty() }?.let { "Lunch: $it" },
                        dinnerText.trim().takeIf { it.isNotEmpty() }?.let { "Dinner: $it" },
                        othersText.trim().takeIf { it.isNotEmpty() }?.let { "Others: $it" }
                    ).joinToString("\n")

                    coroutineScope.launch {
                        val bId = backendPatientId ?: Graph.patientRepository.getOrRegisterBackendPatient(patientId)
                        backendPatientId = bId
                        if (bId == null) {
                            Toast.makeText(context, "Patient not registered with cloud server. Connect to internet to sync.", Toast.LENGTH_LONG).show()
                            return@launch
                        }

                        val req = CreateNutritionAssessmentDto(
                            patientId = bId,
                            gestationalAge = patient?.pregnancyWeek ?: 20,
                            heightCm = heightCm.toFloatOrNull(),
                            currentWeightKg = weightKg.toFloatOrNull(),
                            prePregnancyWeightKg = preWeightKg.toFloatOrNull(),
                            mealBlocks = mealBlocks,
                            dietText = combinedDietText,
                            dietaryPattern = dietaryPattern,
                            foodInsecurity = foodInsecurity
                        )
                        healthViewModel.submitNutritionAssessment(req) { }
                    }
                },
                enabled = !isLoading && hasMealInput,
                isLoading = isLoading,
                containerColor = themePrimary,
                modifier = Modifier.fillMaxWidth()
            )

            // Display Results if Available
            if (latestNutrition != null) {
                val eval = latestNutrition!!
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                Text("Assessment Results & Recommendations", fontWeight = FontWeight.Bold, fontSize = 18.sp)

                // Recorded Meal Blocks Card
                eval.mealBlocks?.let { mb ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Recorded Meals Breakdown", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = themePrimary)
                            mb.breakfast?.let { Text("• Breakfast: $it", fontSize = 13.sp) }
                            mb.lunch?.let { Text("• Lunch: $it", fontSize = 13.sp) }
                            mb.dinner?.let { Text("• Dinner: $it", fontSize = 13.sp) }
                            mb.others?.let { Text("• Snacks/Others: $it", fontSize = 13.sp) }
                        }
                    }
                }

                // Weight Progression Card
                eval.weightProgression?.let { wp ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Weight & BMI Progression", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = themePrimary)
                            wp.currentBmi?.let { bmi ->
                                Text("Current BMI: $bmi kg/m² (${wp.currentBmiCategory ?: "Normal"})", fontSize = 13.sp)
                            }
                            wp.gestationalWeightGainKg?.let { gain ->
                                Text("Gestational Weight Gain: +$gain kg (Target: ${wp.recommendedGainRange ?: "11.5 - 16.0 kg"})", fontSize = 13.sp)
                            }
                            Text(wp.guidance, fontSize = 12.sp, color = MaternalColors.TextSecondary)
                        }
                    }
                }

                // Gaps Card
                if (eval.gaps.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaternalColors.StatusUrgentContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = MaternalColors.StatusUrgent)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Nutritional Gaps Identified:", fontWeight = FontWeight.Bold, color = MaternalColors.StatusUrgent)
                            }
                            eval.gaps.forEach { gap ->
                                Text("• $gap", fontSize = 13.sp, color = MaternalColors.TextPrimary, modifier = Modifier.padding(vertical = 1.dp))
                            }
                        }
                    }
                }

                // Action Recommendations Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaternalColors.StatusRoutineContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = MaternalColors.StatusRoutine)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isAsha) "Nutritional Recommendations for Mother:" else "Nutritional Recommendations for You & Baby:",
                                fontWeight = FontWeight.Bold,
                                color = MaternalColors.StatusRoutine
                            )
                        }
                        eval.recommendations.forEach { rec ->
                            Text("• $rec", fontSize = 13.sp, color = MaternalColors.TextPrimary, modifier = Modifier.padding(vertical = 1.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun NutrientStatPill(
    label: String,
    value: String,
    isGood: Boolean
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isGood) MaternalColors.StatusRoutineContainer else MaternalColors.StatusUrgentContainer
        ),
        modifier = Modifier.padding(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 11.sp, color = MaternalColors.TextSecondary)
            Text(
                value,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = if (isGood) MaternalColors.StatusRoutine else MaternalColors.StatusUrgent
            )
        }
    }
}
