package com.example.sanraksha.front

import android.app.DatePickerDialog
import android.widget.DatePicker
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sanraksha.ui.components.MatriTopAppBar
import com.example.sanraksha.ui.components.PrimaryPillButton
import com.example.sanraksha.ui.theme.MaternalCardShape
import com.example.sanraksha.ui.theme.MaternalColors
import com.example.sanraksha.ui.theme.MaternalFieldShape
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Screen 3: Add Patient Screen (add_patient).
 * Re-architected strictly to Google Stitch specification (media_...aabf7619.jpg).
 * English-only, zero emojis, dynamic care plan preview, Room persistence.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPatientScreen(
    onSaveClick: (String, Int, String, String) -> Unit,
    onBackClick: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var week by remember { mutableStateOf("") }
    var lastCheckupDate by remember { mutableStateOf("") }
    var state by remember { mutableStateOf<String?>("Uttar Pradesh") }

    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _: DatePicker, selectedYear: Int, selectedMonth: Int, selectedDay: Int ->
                lastCheckupDate = String.format(Locale.US, "%02d-%02d-%04d", selectedDay, selectedMonth + 1, selectedYear)
            },
            year, month, day
        )
    }

    val parsedWeek = week.toIntOrNull() ?: 0
    val isFormValid = name.isNotBlank() && parsedWeek in 1..42 && lastCheckupDate.isNotBlank() && state != null

    Scaffold(
        containerColor = MaternalColors.SurfaceBackground,
        topBar = {
            MatriTopAppBar(
                title = "Add New Patient",
                subtitle = "Maternal Registration • MatriAarogya",
                onBackClick = onBackClick
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Field 1: Patient Name
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Patient Name *",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaternalColors.TextPrimary
                    )
                    Text(
                        text = "As per Aadhaar / ID",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaternalColors.TextMuted
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Patient Name",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    placeholder = { Text("Enter full legal name", color = MaternalColors.TextMuted) },
                    singleLine = true,
                    shape = MaternalFieldShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaternalColors.CardBorder,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Field 2: Pregnancy Week
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pregnancy Week *",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaternalColors.TextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Week 1 – 42",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = week,
                    onValueChange = { week = it },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Week",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        Text(
                            text = "wks",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaternalColors.TextSecondary,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    },
                    placeholder = { Text("Enter week (e.g. 14)", color = MaternalColors.TextMuted) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = MaternalFieldShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaternalColors.CardBorder,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Field 3: Last Checkup Date
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Last Checkup Date *",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaternalColors.TextPrimary
                    )
                    Text(
                        text = "Prior ANC record",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaternalColors.TextMuted
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { datePickerDialog.show() }
                ) {
                    OutlinedTextField(
                        value = lastCheckupDate,
                        onValueChange = {},
                        enabled = false,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Checkup Date",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Pick Date",
                                tint = MaternalColors.TextSecondary
                            )
                        },
                        placeholder = { Text("DD-MM-YYYY", color = MaternalColors.TextMuted) },
                        shape = MaternalFieldShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = MaternalColors.TextPrimary,
                            disabledBorderColor = MaternalColors.CardBorder,
                            disabledContainerColor = Color.White,
                            disabledLeadingIconColor = MaterialTheme.colorScheme.primary,
                            disabledTrailingIconColor = MaternalColors.TextSecondary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Field 4: State / Healthcare District Zone
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "State *",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaternalColors.TextPrimary
                    )
                    Text(
                        text = "Healthcare District Zone",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaternalColors.TextMuted
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                AddPatientStateDropdown(state) { state = it }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Stitch Calculated Care Plan Preview Card
            val trimesterLabel = when {
                parsedWeek <= 12 -> "1st Trimester (Week $parsedWeek)"
                parsedWeek <= 27 -> "2nd Trimester (Week $parsedWeek)"
                parsedWeek in 28..42 -> "3rd Trimester (Week $parsedWeek)"
                else -> "Awaiting gestational week"
            }
            val calculatedDueDate = remember(lastCheckupDate, parsedWeek) {
                if (lastCheckupDate.isNotBlank()) {
                    try {
                        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.US)
                        val c = Calendar.getInstance()
                        val parsed = sdf.parse(lastCheckupDate)
                        if (parsed != null) {
                            c.time = parsed
                            c.add(Calendar.DAY_OF_MONTH, 28) // Next monthly ANC visit
                            SimpleDateFormat("MMMM dd, yyyy", Locale.US).format(c.time)
                        } else "Pending valid checkup date"
                    } catch (e: Exception) {
                        "Pending valid checkup date"
                    }
                } else "Enter prior checkup date"
            }

            Card(
                shape = MaternalCardShape,
                colors = CardDefaults.cardColors(containerColor = MaternalColors.StatusRoutineContainer),
                border = BorderStroke(1.dp, MaternalColors.StatusRoutineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaternalColors.StatusRoutine,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Calculated Care Plan:",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaternalColors.StatusRoutine
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Stage: $trimesterLabel • Next ANC visit due: $calculatedDueDate",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaternalColors.TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary CTA: Save & Register Patient
            PrimaryPillButton(
                text = "Save & Register Patient",
                enabled = isFormValid,
                onClick = {
                    if (isFormValid) {
                        onSaveClick(name.trim(), parsedWeek, lastCheckupDate, state ?: "")
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary
            )

            // Secondary Action: Discard changes and return
            TextButton(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Discard changes and return",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaternalColors.TextSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPatientStateDropdown(
    selectedState: String?,
    onStateChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val states = listOf(
        "Andhra Pradesh", "Arunachal Pradesh", "Assam", "Bihar", "Chhattisgarh",
        "Goa", "Gujarat", "Haryana", "Himachal Pradesh", "Jharkhand",
        "Karnataka", "Kerala", "Madhya Pradesh", "Maharashtra", "Manipur",
        "Meghalaya", "Mizoram", "Nagaland", "Odisha", "Punjab",
        "Rajasthan", "Sikkim", "Tamil Nadu", "Telangana", "Tripura",
        "Uttar Pradesh", "Uttarakhand", "West Bengal"
    ).sorted()

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedState ?: "",
            onValueChange = {},
            readOnly = true,
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            shape = MaternalFieldShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaternalColors.CardBorder,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            states.forEach { stateName ->
                DropdownMenuItem(
                    text = { Text(stateName, style = MaterialTheme.typography.bodyMedium) },
                    onClick = {
                        onStateChange(stateName)
                        expanded = false
                    }
                )
            }
        }
    }
}
