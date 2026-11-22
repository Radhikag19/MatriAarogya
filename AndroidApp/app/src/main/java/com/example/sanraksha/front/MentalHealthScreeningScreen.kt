package com.example.sanraksha.front

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.sanraksha.UserProfileManager
import com.example.sanraksha.UserRole
import com.example.sanraksha.ui.components.ClinicalAlertCard
import com.example.sanraksha.ui.components.ClinicalUrgencyTier
import com.example.sanraksha.ui.components.MatriTopAppBar
import com.example.sanraksha.ui.components.PrimaryPillButton
import com.example.sanraksha.ui.theme.*

data class PhqQuestion(
    val key: String,
    val text: String,
    val description: String,
    val isSafetyQuestion: Boolean = false
)

val PHQ9_QUESTION_LIST = listOf(
    PhqQuestion("phq_anhedonia", "1. Little interest or pleasure in doing things", "Loss of enjoyment in daily activities or hobbies"),
    PhqQuestion("phq_depressed_mood", "2. Feeling down, depressed, or hopeless", "Persistent sadness or emotional low"),
    PhqQuestion("phq_sleep", "3. Trouble falling or staying asleep, or sleeping too much", "Insomnia, frequent waking, or excessive sleeping"),
    PhqQuestion("phq_fatigue", "4. Feeling tired or having little energy", "Unusual physical exhaustion unrelated to exertion"),
    PhqQuestion("phq_appetite", "5. Poor appetite or overeating", "Significant changes in hunger or dietary intake"),
    PhqQuestion("phq_worthlessness", "6. Feeling bad about yourself — or that you are a failure", "Feelings of guilt, inadequacy, or letting family down"),
    PhqQuestion("phq_concentration", "7. Trouble concentrating on things", "Difficulty focusing on conversations, tasks, or media"),
    PhqQuestion("phq_psychomotor", "8. Moving or speaking noticeably slowly, or being restless", "Sluggishness or fidgety/agitated movement"),
    PhqQuestion(
        "phq_suicidal_ideation",
        "9. Thoughts that you would be better off dead, or of hurting yourself",
        "Critical safety indicator — any positive response triggers immediate clinical review",
        isSafetyQuestion = true
    )
)

// Response options without score points to preserve respondent objectivity and clinical integrity
val RESPONSE_OPTIONS = listOf(
    0 to "Not at all",
    1 to "Several days",
    2 to "More than half the days",
    3 to "Nearly every day"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MentalHealthScreeningScreen(
    patientId: Long,
    navController: NavHostController,
    onProceedToContext: (patientId: Long, phqScores: Map<String, Int>) -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val currentRole by UserProfileManager.currentRole.collectAsState()
    val isAsha = currentRole == UserRole.ASHA_WORKER
    val themePrimary = if (isAsha) MaternalColors.AshaPrimary else MaternalColors.MotherPrimary

    // State holding the selected value (0..3) for each of the 9 questions
    val answers = remember { mutableStateMapOf<String, Int>() }

    val answeredCount = answers.size
    val isItem9Positive = (answers["phq_suicidal_ideation"] ?: 0) > 0

    Scaffold(
        topBar = {
            MatriTopAppBar(
                title = UserProfileManager.getMentalHealthScreenTitle(),
                subtitle = "Standardized PHQ-9 Questionnaire",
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
            // 2-week observation instruction banner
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
                        text = "Over the last 2 weeks, how often have you been bothered by any of the following problems? Please answer each question honestly.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaternalColors.TextPrimary
                    )
                }
            }

            // Progress Tracker: Question completion only (no running score during screening)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Questions Completed",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$answeredCount / 9",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = themePrimary
                        )
                    }

                    LinearProgressIndicator(
                        progress = { answeredCount / 9f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = themePrimary,
                        trackColor = themePrimary.copy(alpha = 0.15f)
                    )

                    if (isItem9Positive) {
                        ClinicalAlertCard(
                            urgencyTier = ClinicalUrgencyTier.EMERGENCY,
                            triggerTitle = "Acute Safety Flag Triggered (Question 9)",
                            actionText = "Patient endorsed self-harm thoughts. Immediate clinical evaluation and supportive observation required.",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // 9 PHQ-9 Question Cards
            PHQ9_QUESTION_LIST.forEachIndexed { index, q ->
                val selectedScore = answers[q.key]
                val isAnswered = selectedScore != null
                val isSafetyAlert = q.isSafetyQuestion && (selectedScore ?: 0) > 0

                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSafetyAlert) MaternalColors.StatusCriticalContainer else MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (q.isSafetyQuestion) {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = "Safety Alert",
                                    tint = MaternalColors.StatusCritical,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = q.text,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSafetyAlert) MaternalColors.StatusCritical else MaternalColors.TextPrimary
                            )
                        }

                        Text(
                            text = q.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaternalColors.TextSecondary
                        )

                        // 4 Radio options without score values
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            RESPONSE_OPTIONS.forEach { (value, label) ->
                                val isSelected = selectedScore == value
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isSelected) themePrimary.copy(alpha = 0.12f)
                                            else Color.Transparent
                                        )
                                        .clickable { answers[q.key] = value }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { answers[q.key] = value },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = themePrimary
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = MaternalColors.TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Primary Pill Button: Proceed to contextual risk evaluation
            PrimaryPillButton(
                text = if (answeredCount == 9) "Continue to Contextual Assessment ➔" else "Complete All 9 Questions to Proceed",
                onClick = {
                    if (answeredCount < 9) {
                        val missing = 9 - answeredCount
                        Toast.makeText(context, "Please answer all 9 questions ($missing remaining)", Toast.LENGTH_SHORT).show()
                    } else {
                        onProceedToContext(patientId, answers.toMap())
                    }
                },
                enabled = answeredCount == 9,
                containerColor = themePrimary,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
