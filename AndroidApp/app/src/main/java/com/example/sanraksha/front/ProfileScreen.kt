package com.example.sanraksha.front

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Tab
import androidx.compose.material.TabRow
import androidx.compose.material.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.sanraksha.PhysicalVitalsGuidance
import com.example.sanraksha.UserProfileManager
import com.example.sanraksha.UserRole
import com.example.sanraksha.ui.components.MatriTopAppBar
import com.example.sanraksha.ui.components.PrimaryPillButton
import com.example.sanraksha.ui.theme.MaternalCardShape
import com.example.sanraksha.ui.theme.MaternalChipShape
import com.example.sanraksha.ui.theme.MaternalColors
import com.example.sanraksha.ui.theme.MaternalPillShape

/**
 * Screen 4: Patient Profile Hub (profile/{patientId}).
 * Conforms strictly to Stitch design specification.
 * English only, zero emojis, YCharts longitudinal trends, 7 clinical action launchers.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    patientId: Long,
    patientViewModel: PatientViewModel = viewModel(),
    vitalsViewModel: VitalsViewModel = viewModel(),
    navController: NavHostController
) {
    val patient by patientViewModel.getAPatientById(patientId).collectAsState(initial = null)
    val vitalsList by vitalsViewModel.getVitalsByPatientId(patientId).collectAsState(initial = emptyList())
    val currentRole by UserProfileManager.currentRole.collectAsState()
    val isAsha = currentRole == UserRole.ASHA_WORKER
    var selectedTabIndex by remember { mutableStateOf(0) }

    Scaffold(
        containerColor = MaternalColors.SurfaceBackground,
        topBar = {
            MatriTopAppBar(
                title = patient?.name ?: "Maternal Profile",
                subtitle = if (isAsha) "Maternal Clinical Dossier" else "My Pregnancy Care Journey",
                onBackClick = { navController.popBackStack() },
                actions = {
                    ProfileBadgePill(modifier = Modifier.padding(end = 12.dp))
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
        ) {
            // 1. Patient Demographics Header Card
            item {
                patient?.let { p ->
                    Card(
                        shape = MaternalCardShape,
                        colors = CardDefaults.cardColors(
                            containerColor = if (isAsha) MaternalColors.AshaPrimaryContainer else MaternalColors.MotherPrimaryContainer
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isAsha) MaternalColors.AshaPrimary.copy(alpha = 0.3f) else MaternalColors.MotherPrimary.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                modifier = Modifier.size(52.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isAsha) Icons.Default.Person else Icons.Default.Face,
                                        contentDescription = null,
                                        tint = if (isAsha) MaternalColors.AshaPrimary else MaternalColors.MotherPrimary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = p.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isAsha) MaternalColors.AshaPrimaryDark else MaternalColors.MotherPrimaryDark
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Week ${p.pregnancyWeek} • Trimester ${(p.pregnancyWeek / 13) + 1} • State: ${p.state}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaternalColors.TextPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Last Checkup: ${p.lastCheckup}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaternalColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // 2. Maternal Mental Health & PHQ-9 Card
            item {
                Card(
                    shape = MaternalCardShape,
                    colors = CardDefaults.cardColors(containerColor = MaternalColors.CardSurface),
                    border = BorderStroke(1.dp, MaternalColors.CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Face,
                                contentDescription = null,
                                tint = Color(0xFF7B1FA2),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isAsha) "Maternal Mental Health & Postpartum" else "Emotional Well-Being & Mood Check",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4A148C)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isAsha) {
                                "PHQ-9 depression screening, acute safety assessment & visit-over-visit trajectory."
                            } else {
                                "Your emotional peace and happiness are essential for you and your baby. Take a quick check-in anytime."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaternalColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { navController.navigate(Screens.MentalHealthScreening.passId(patientId)) },
                                modifier = Modifier.weight(1.2f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B1FA2)),
                                shape = MaternalPillShape
                            ) {
                                Text(
                                    text = if (isAsha) "Start PHQ-9 Screen" else "Check My Mood",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = { navController.navigate(Screens.PatientHistory.passId(patientId)) },
                                modifier = Modifier.weight(1f),
                                shape = MaternalPillShape,
                                border = BorderStroke(1.dp, Color(0xFF7B1FA2)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF7B1FA2))
                            ) {
                                Text(
                                    text = "Trajectory",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // 3. Longitudinal Trends Section with TabRow
            item {
                Card(
                    shape = MaternalCardShape,
                    colors = CardDefaults.cardColors(containerColor = MaternalColors.CardSurface),
                    border = BorderStroke(1.dp, MaternalColors.CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Longitudinal Vitals Trends",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaternalColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        TabRow(
                            selectedTabIndex = selectedTabIndex,
                            backgroundColor = Color(0xFFF1F5F9),
                            contentColor = MaterialTheme.colorScheme.primary,
                            indicator = { tabPositions ->
                                Box(
                                    modifier = Modifier
                                        .tabIndicatorOffset(tabPositions[selectedTabIndex])
                                        .height(3.dp)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            },
                            modifier = Modifier.clip(MaternalChipShape)
                        ) {
                            Tab(
                                selected = selectedTabIndex == 0,
                                onClick = { selectedTabIndex = 0 },
                                text = { Text("Blood Pressure", fontWeight = FontWeight.SemiBold, fontSize = 12.sp) }
                            )
                            Tab(
                                selected = selectedTabIndex == 1,
                                onClick = { selectedTabIndex = 1 },
                                text = { Text("BMI / Weight", fontWeight = FontWeight.SemiBold, fontSize = 12.sp) }
                            )
                            Tab(
                                selected = selectedTabIndex == 2,
                                onClick = { selectedTabIndex = 2 },
                                text = { Text("Heart Rate", fontWeight = FontWeight.SemiBold, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }

            // Trend Chart Body
            item {
                when (selectedTabIndex) {
                    0 -> BPSection(vitalsList)
                    1 -> BMISection(vitalsList)
                    2 -> HRSection(vitalsList)
                }
            }

            // 4. Clinical Action Launchers (7 Functional Launchers)
            item {
                Text(
                    text = if (isAsha) "Clinical Management & Assessments" else "My Health Assessments & Tracking",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaternalColors.TextPrimary,
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Launcher 1: Record Vitals
                    ProfileLauncherCard(
                        title = UserProfileManager.getRecordVitalsButtonText(),
                        subtitle = "Clinical checkup & on-device TFLite risk prediction",
                        icon = Icons.Default.Favorite,
                        containerColor = MaternalColors.AshaPrimaryContainer,
                        accentColor = MaternalColors.AshaPrimary,
                        onClick = { navController.navigate(Screens.RecordVitals.passId(patientId)) }
                    )

                    // Launcher 2: Maternal Mental Health
                    ProfileLauncherCard(
                        title = UserProfileManager.getMentalHealthButtonText(),
                        subtitle = "PHQ-9 screening & contextual risk evaluation",
                        icon = Icons.Default.Face,
                        containerColor = Color(0xFFF3E5F5),
                        accentColor = Color(0xFF7B1FA2),
                        onClick = { navController.navigate(Screens.MentalHealthScreening.passId(patientId)) }
                    )

                    // Launcher 3: Longitudinal History
                    ProfileLauncherCard(
                        title = UserProfileManager.getHistoryButtonText(),
                        subtitle = "Append-only visit records & longitudinal trajectory",
                        icon = Icons.Default.DateRange,
                        containerColor = Color(0xFFE2E8F0),
                        accentColor = Color(0xFF475569),
                        onClick = { navController.navigate(Screens.PatientHistory.passId(patientId)) }
                    )

                    // Launcher 4: Maternal Diet & Nutrition
                    ProfileLauncherCard(
                        title = UserProfileManager.getNutritionButtonText(),
                        subtitle = "4-block meal recall & ICMR-NIN 2020 RDA gap check",
                        icon = Icons.Default.Favorite,
                        containerColor = MaternalColors.StatusUrgentContainer,
                        accentColor = MaternalColors.StatusUrgent,
                        onClick = { navController.navigate(Screens.NutritionAssessment.passId(patientId)) }
                    )

                    // Launcher 5: Maternal Immunization Tracker
                    ProfileLauncherCard(
                        title = UserProfileManager.getImmunizationButtonText(),
                        subtitle = "UIP Td schedule, Tdap, flu & HBsAg screening",
                        icon = Icons.Default.DateRange,
                        containerColor = MaternalColors.StatusTimelyContainer,
                        accentColor = MaternalColors.StatusTimely,
                        onClick = { navController.navigate(Screens.ImmunizationTracking.passId(patientId)) }
                    )

                    // Launcher 6: Prioritized Action Plan
                    ProfileLauncherCard(
                        title = UserProfileManager.getActionPlanButtonText(),
                        subtitle = "5-tier clinical priority home-visit actions & referrals",
                        icon = Icons.Default.DateRange,
                        containerColor = Color(0xFFFFE0B2),
                        accentColor = Color(0xFFD84315),
                        onClick = { navController.navigate(Screens.ActionPlan.passId(patientId)) }
                    )

                    // Launcher 7: Comprehensive Health Dossier
                    ProfileLauncherCard(
                        title = UserProfileManager.getDossierButtonText(),
                        subtitle = "Holistic 5-domain consolidated clinical summary",
                        icon = Icons.Default.Info,
                        containerColor = Color(0xFFEDE7F6),
                        accentColor = Color(0xFF4A148C),
                        onClick = { navController.navigate(Screens.ComprehensiveSummary.passId(patientId)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileLauncherCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        shape = MaternalCardShape,
        colors = CardDefaults.cardColors(containerColor = MaternalColors.CardSurface),
        border = BorderStroke(1.dp, MaternalColors.CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = containerColor,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaternalColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaternalColors.TextSecondary
                )
            }

            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = "Navigate",
                tint = MaternalColors.TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
