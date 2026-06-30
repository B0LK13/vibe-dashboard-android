package com.vibecoding.android.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vibecoding.android.domain.model.Insight
import com.vibecoding.android.domain.model.InsightType
import com.vibecoding.android.presentation.theme.ElectricBlue
import com.vibecoding.android.presentation.theme.MintGreen
import com.vibecoding.android.presentation.theme.NeonPurple
import com.vibecoding.android.presentation.theme.SolarYellow
import com.vibecoding.android.presentation.theme.VibeCodingTheme

@Composable
fun InsightCard(
    insight: Insight,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val (icon, color) = insightIconAndColor(insight.type)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(com.vibecoding.android.presentation.theme.CardShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .border(
                width = 1.dp,
                color = if (insight.isRead) MaterialTheme.colorScheme.outlineVariant else color.copy(alpha = 0.5f),
                shape = com.vibecoding.android.presentation.theme.CardShape
            )
            .noRippleClickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f))
                    .border(
                        width = 1.dp,
                        color = color.copy(alpha = 0.4f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = insight.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = insight.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

private fun insightIconAndColor(type: InsightType): Pair<ImageVector, Color> = when (type) {
    InsightType.PRODUCTIVITY -> Icons.AutoMirrored.Filled.TrendingUp to NeonPurple
    InsightType.MOOD -> Icons.Default.EmojiEmotions to ElectricBlue
    InsightType.STREAK -> Icons.Default.Bolt to SolarYellow
    InsightType.VIBE -> Icons.Default.Lightbulb to MintGreen
    InsightType.GOAL -> Icons.Default.Flag to NeonPurple
}

@Preview
@Composable
private fun InsightCardPreview() {
    VibeCodingTheme {
        InsightCard(
            insight = Insight(
                title = "Peak Coding Day",
                description = "You log the most vibe coding time on Tuesday (avg 92 min).",
                type = InsightType.PRODUCTIVITY
            )
        )
    }
}
