package com.vibecoding.android.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vibecoding.android.presentation.theme.CardShape
import com.vibecoding.android.presentation.theme.ElectricBlue
import com.vibecoding.android.presentation.theme.MintGreen
import com.vibecoding.android.presentation.theme.NeonPurple
import com.vibecoding.android.presentation.theme.VibeCodingTheme
import java.time.Duration

@Composable
fun ProductivityCard(
    title: String,
    value: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    glowColor: Color = NeonPurple,
    progress: Float? = null
) {
    GlassCard(
        modifier = modifier,
        glowColor = glowColor
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 4.dp)
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            if (progress != null) {
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .clip(CardShape),
                    color = glowColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@Composable
fun ProductivitySummaryRow(
    totalSessions: Int,
    totalDuration: Duration,
    averageScore: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ProductivityCard(
            title = "Sessions",
            value = totalSessions.toString(),
            modifier = Modifier.weight(1f),
            glowColor = NeonPurple
        )
        ProductivityCard(
            title = "Total Time",
            value = formatDurationShort(totalDuration),
            modifier = Modifier.weight(1f),
            glowColor = ElectricBlue
        )
        ProductivityCard(
            title = "Avg Score",
            value = "$averageScore",
            subtitle = "/100",
            modifier = Modifier.weight(1f),
            glowColor = MintGreen,
            progress = averageScore / 100f
        )
    }
}

private fun formatDurationShort(duration: Duration): String {
    val safeDuration = if (duration.isNegative) Duration.ZERO else duration
    val hours = safeDuration.toHours()
    val minutes = safeDuration.toMinutes() % 60
    return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
}

@Preview
@Composable
private fun ProductivitySummaryRowPreview() {
    VibeCodingTheme {
        ProductivitySummaryRow(
            totalSessions = 24,
            totalDuration = Duration.ofHours(18).plusMinutes(45),
            averageScore = 78
        )
    }
}
