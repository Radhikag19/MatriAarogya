package com.example.sanraksha.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sanraksha.ui.theme.MaternalCardShape
import com.example.sanraksha.ui.theme.MaternalColors

/**
 * Standardized MatriAarogya Dashboard Tri-Metric Counter Card.
 * Clean, accessible, touch-friendly card displaying a prominent numeric metric and label.
 */
@Composable
fun MetricCounterCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaternalColors.TextPrimary,
    onClick: (() -> Unit)? = null
) {
    Card(
        shape = MaternalCardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaternalColors.CardSurface
        ),
        border = BorderStroke(1.dp, MaternalColors.CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                fontSize = 26.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaternalColors.TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
