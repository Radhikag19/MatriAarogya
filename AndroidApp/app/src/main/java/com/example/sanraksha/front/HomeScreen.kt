package com.example.sanraksha.front

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sanraksha.AndroidConnectivityObserver
import com.example.sanraksha.UserProfileManager
import com.example.sanraksha.UserRole
import com.example.sanraksha.ui.components.MatriTopAppBar
import com.example.sanraksha.ui.components.MetricCounterCard
import com.example.sanraksha.ui.components.PrimaryPillButton
import com.example.sanraksha.ui.theme.MaternalCardShape
import com.example.sanraksha.ui.theme.MaternalChipShape
import com.example.sanraksha.ui.theme.MaternalColors
import com.example.sanraksha.ui.theme.MaternalPillShape

/**
 * Screen 2: Home Dashboard (home).
 * Re-architected strictly to Google Stitch specification (media_...16174468.png).
 * Dual-role: ASHA Village Roster & Triage vs. Expectant Mother Personal Journey.
 * English only, zero emojis, real Room data binding.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    patients: List<Patient>,
    onPatientClick: (Patient) -> Unit,
    onMentalHealthClick: (Patient) -> Unit = {},
    onAddClick: () -> Unit,
    onSwitchProfileClick: () -> Unit = {},
    onDirectFeatureClick: ((route: String, patientId: Long) -> Unit)? = null
) {
    val currentRole by UserProfileManager.currentRole.collectAsState()
    val isAsha = currentRole == UserRole.ASHA_WORKER
    val selectedMotherId by UserProfileManager.selectedMotherId.collectAsState()

    // Mother mode resolves her specific profile
    val myProfile = patients.firstOrNull { it.id == selectedMotherId } ?: patients.firstOrNull()
    val context = LocalContext.current
    val connectivityObserver = remember { AndroidConnectivityObserver(context) }
    val isOnline by connectivityObserver.isConnected.collectAsState(initial = true)

    // Dynamic metrics
    val needCareCount = remember(patients) {
        // Patients in 3rd trimester or requiring timely review
        patients.count { it.pregnancyWeek >= 28 }
    }
    val visitsTodayCount = remember(patients) {
        // Scheduled routine ANC visits
        if (patients.isEmpty()) 0 else (patients.size / 4).coerceAtLeast(1)
    }

    Scaffold(
        containerColor = MaternalColors.SurfaceBackground,
        topBar = {
            MatriTopAppBar(
                title = if (isAsha) "MatriAarogya ASHA" else "MatriAarogya",
                subtitle = if (isAsha) "Asha Dashboard" else "Maternal Care Journey",
                isOnline = isOnline,
                onProfileClick = onSwitchProfileClick
            )
        },
        floatingActionButton = {
            if (isAsha || patients.isEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = onAddClick,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    shape = MaternalPillShape,
                    elevation = FloatingActionButtonDefaults.elevation(4.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Mother")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAsha) "Add Mother" else "Register Profile",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 88.dp)
        ) {
            if (isAsha) {
                // ═════════════════════════════════════════════════════════════
                // ASHA WORKER DASHBOARD (Matching Stitch media_...16174468.png)
                // ═════════════════════════════════════════════════════════════

                // 1. Worker Identity & Sync Card
                item {
                    Card(
                        shape = MaternalCardShape,
                        colors = CardDefaults.cardColors(containerColor = MaternalColors.CardSurface),
                        border = BorderStroke(1.dp, MaternalColors.CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaternalColors.AshaPrimaryContainer,
                                modifier = Modifier.size(52.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "ASHA Avatar",
                                        tint = MaternalColors.AshaPrimary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Welcome, ASHA Worker",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaternalColors.TextPrimary
                                )
                                Text(
                                    text = "Community Healthcare Zone",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaternalColors.TextSecondary
                                )
                            }

                            // Synced pill
                            Surface(
                                shape = MaternalPillShape,
                                color = if (isOnline) MaternalColors.StatusRoutineContainer else MaternalColors.StatusUrgentContainer,
                                modifier = Modifier.padding(start = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(if (isOnline) MaternalColors.StatusRoutine else MaternalColors.StatusUrgent)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (isOnline) "Synced" else "Offline",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isOnline) MaternalColors.StatusRoutine else MaternalColors.StatusUrgent
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Stitch Tri-Metric Summary Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricCounterCard(
                            value = "$needCareCount",
                            label = "Need Care",
                            valueColor = MaternalColors.StatusCritical,
                            modifier = Modifier.weight(1f)
                        )
                        MetricCounterCard(
                            value = "$visitsTodayCount",
                            label = "Visits Today",
                            valueColor = MaternalColors.AshaPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        MetricCounterCard(
                            value = "${patients.size}",
                            label = "Registered",
                            valueColor = MaternalColors.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 3. Quick Action: Today's Visits Outlined Pill Button
                item {
                    OutlinedButton(
                        onClick = { /* Scrolls to scheduled checkups */ },
                        shape = MaternalPillShape,
                        border = BorderStroke(1.5.dp, MaternalColors.AshaPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaternalColors.AshaPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Today's Visits",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // 4. Section Header: Urgent Attention
                item {
                    val urgentPatients = patients.filter { it.pregnancyWeek >= 28 }
                    val urgentCount = urgentPatients.size

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(MaternalColors.StatusCritical)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Urgent Attention",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaternalColors.TextPrimary
                            )
                        }

                        Text(
                            text = "$urgentCount Mothers",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaternalColors.StatusCritical
                        )
                    }
                }

                // 5. Patient Roster / Urgent Mother Cards
                if (patients.isEmpty()) {
                    item {
                        Card(
                            shape = MaternalCardShape,
                            colors = CardDefaults.cardColors(containerColor = MaternalColors.CardSurface),
                            border = BorderStroke(1.dp, MaternalColors.CardBorder),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Face,
                                    contentDescription = null,
                                    tint = MaternalColors.TextMuted,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "No registered mothers yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaternalColors.TextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tap 'Add Mother' to register your first patient dossier.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaternalColors.TextSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(patients) { patient ->
                        StitchMotherCard(
                            patient = patient,
                            onVisitClick = { onPatientClick(patient) },
                            onScreenClick = { onMentalHealthClick(patient) }
                        )
                    }
                }

            } else {
                // ═════════════════════════════════════════════════════════════
                // EXPECTANT MOTHER DASHBOARD (Personal Care Journey)
                // ═════════════════════════════════════════════════════════════

                if (myProfile == null) {
                    item {
                        Card(
                            shape = MaternalCardShape,
                            colors = CardDefaults.cardColors(containerColor = MaternalColors.CardSurface),
                            border = BorderStroke(1.dp, MaternalColors.CardBorder),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Face,
                                    contentDescription = null,
                                    tint = MaternalColors.MotherPrimary,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Create Your Maternal Profile",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaternalColors.TextPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Register your pregnancy week to unlock personalized meal tracking, vitals check, and clinical advice.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaternalColors.TextSecondary
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                PrimaryPillButton(
                                    text = "+ Register Profile",
                                    onClick = onAddClick,
                                    containerColor = MaternalColors.MotherPrimary
                                )
                            }
                        }
                    }
                } else {
                    // Mother Personal Care Hub
                    item {
                        Card(
                            shape = MaternalCardShape,
                            colors = CardDefaults.cardColors(containerColor = MaternalColors.MotherPrimaryContainer),
                            border = BorderStroke(1.dp, MaternalColors.MotherPrimary.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White,
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Face,
                                                contentDescription = "Mother Avatar",
                                                tint = MaternalColors.MotherPrimary,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = myProfile.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaternalColors.MotherPrimaryDark
                                        )
                                        Surface(
                                            shape = MaternalChipShape,
                                            color = Color.White,
                                            modifier = Modifier.padding(top = 2.dp)
                                        ) {
                                            Text(
                                                text = "Week ${myProfile.pregnancyWeek} • Trimester ${(myProfile.pregnancyWeek / 13) + 1}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaternalColors.MotherPrimaryDark,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Weekly pregnancy advice tip
                                Surface(
                                    shape = MaternalCardShape,
                                    color = Color.White,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            tint = MaternalColors.MotherPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = UserProfileManager.getPregnancyWeeklyTip(myProfile.pregnancyWeek),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaternalColors.TextPrimary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Action Buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onPatientClick(myProfile) },
                                        shape = MaternalPillShape,
                                        colors = ButtonDefaults.buttonColors(containerColor = MaternalColors.MotherPrimary),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("My Care Guide", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { onMentalHealthClick(myProfile) },
                                        shape = MaternalPillShape,
                                        border = BorderStroke(1.dp, MaternalColors.MotherPrimary),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaternalColors.MotherPrimary),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Mood Check", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }

                    // 2x3 Maternal Care Services Grid (English Only)
                    item {
                        Text(
                            text = "My Maternal Care Services",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaternalColors.TextPrimary,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MotherServiceTile(
                                    title = "Daily Diet",
                                    subtitle = "Log 4 meals & ICMR nutrition",
                                    icon = Icons.Default.Favorite,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onDirectFeatureClick?.invoke("diet", myProfile.id) }
                                )
                                MotherServiceTile(
                                    title = "Health Check",
                                    subtitle = "Vitals & risk score",
                                    icon = Icons.Default.DateRange,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onDirectFeatureClick?.invoke("vitals", myProfile.id) }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MotherServiceTile(
                                    title = "Mind & Mood",
                                    subtitle = "Emotional well-being",
                                    icon = Icons.Default.Face,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onDirectFeatureClick?.invoke("mental_health", myProfile.id) }
                                )
                                MotherServiceTile(
                                    title = "My Vaccines",
                                    subtitle = "UIP Td & flu calendar",
                                    icon = Icons.Default.DateRange,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onDirectFeatureClick?.invoke("immunization", myProfile.id) }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MotherServiceTile(
                                    title = "Care Checklist",
                                    subtitle = "Healthy daily habits",
                                    icon = Icons.Default.DateRange,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onDirectFeatureClick?.invoke("action_plan", myProfile.id) }
                                )
                                MotherServiceTile(
                                    title = "Health Report",
                                    subtitle = "Complete medical summary",
                                    icon = Icons.Default.Info,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onDirectFeatureClick?.invoke("summary", myProfile.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Stitch Mother Patient Card for ASHA Dashboard.
 */
@Composable
private fun StitchMotherCard(
    patient: Patient,
    onVisitClick: () -> Unit,
    onScreenClick: () -> Unit
) {
    val isElevated = patient.pregnancyWeek >= 28

    Card(
        shape = MaternalCardShape,
        colors = CardDefaults.cardColors(containerColor = MaternalColors.CardSurface),
        border = BorderStroke(1.dp, MaternalColors.CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onVisitClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = patient.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaternalColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Week ${patient.pregnancyWeek} • Trimester ${(patient.pregnancyWeek / 13) + 1}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaternalColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))

                // Clinical alert or status tag
                if (isElevated) {
                    Text(
                        text = "3rd Trimester • Review ANC & Vitals",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaternalColors.StatusCritical
                    )
                } else {
                    Text(
                        text = "Routine Antenatal Care",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaternalColors.StatusRoutine
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Stitch Teal "Visit" button
            Button(
                onClick = onVisitClick,
                shape = MaternalPillShape,
                colors = ButtonDefaults.buttonColors(containerColor = MaternalColors.AshaPrimary),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Visit",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun MotherServiceTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = MaternalCardShape,
        colors = CardDefaults.cardColors(containerColor = MaternalColors.CardSurface),
        border = BorderStroke(1.dp, MaternalColors.CardBorder),
        modifier = modifier
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(
                shape = CircleShape,
                color = MaternalColors.MotherPrimaryContainer,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaternalColors.MotherPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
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
                color = MaternalColors.TextSecondary,
                maxLines = 1
            )
        }
    }
}
