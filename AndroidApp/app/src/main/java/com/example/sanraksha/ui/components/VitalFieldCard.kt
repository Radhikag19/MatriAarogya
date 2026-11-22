package com.example.sanraksha.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sanraksha.ui.theme.MaternalColors
import com.example.sanraksha.ui.theme.MaternalFieldShape

/**
 * Standardized MatriAarogya Vital Field Input Component.
 * Supports label with red asterisk for mandatory fields, unit suffixes, validation error states, and icons.
 */
@Composable
fun VitalFieldCard(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    placeholder: String? = null,
    isRequired: Boolean = false,
    errorMessage: String? = null,
    leadingIcon: ImageVector? = null,
    keyboardType: KeyboardType = KeyboardType.Decimal
) {
    val isError = !errorMessage.isNullOrBlank()

    Column(modifier = modifier.fillMaxWidth()) {
        // Label with Optional Required Asterisk
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaternalColors.TextPrimary
            )
            if (isRequired) {
                Text(
                    text = " *",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaternalColors.StatusCritical
                )
            }
        }

        // Outlined Input Field
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            isError = isError,
            placeholder = {
                if (placeholder != null) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaternalColors.TextMuted
                    )
                }
            },
            leadingIcon = if (leadingIcon != null) {
                {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = label,
                        tint = if (isError) MaternalColors.StatusCritical else MaterialTheme.colorScheme.primary
                    )
                }
            } else null,
            trailingIcon = if (unit != null) {
                {
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaternalColors.TextSecondary,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true,
            shape = MaternalFieldShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaternalColors.CardBorder,
                errorBorderColor = MaternalColors.StatusCritical,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // Error message if present
        if (isError) {
            Text(
                text = errorMessage.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaternalColors.StatusCritical,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }
    }
}
