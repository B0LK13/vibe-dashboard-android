package com.vibecoding.android.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.VibeType
import com.vibecoding.android.presentation.theme.VibeCodingTheme
import com.vibecoding.android.presentation.viewmodel.VibeMoodPoint
import com.vibecoding.android.presentation.theme.color

@Composable
fun VibeMoodChart(
    data: List<VibeMoodPoint>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Flow Analysis",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Total minutes per vibe",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        if (data.isEmpty()) {
            Text(
                text = "Complete a few sessions with mood tags to see your flow analysis.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return
        }

        val grouped = data.groupBy { it.vibe }
            .mapValues { entry ->
                entry.value
                    .map { it.averageMinutes.coerceAtLeast(0f) }
                    .sum()
            }
        val maxValue = grouped.values.maxOrNull()?.takeIf { it.isFinite() }?.coerceAtLeast(1f) ?: 1f

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            grouped.entries.sortedByDescending { it.value }.forEach { (vibe, totalMinutes) ->
                VibeBar(
                    vibe = vibe,
                    totalMinutes = totalMinutes,
                    maxValue = maxValue
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "0 min",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${maxValue.toInt()} min",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun VibeBar(
    vibe: VibeType,
    totalMinutes: Float,
    maxValue: Float
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = vibe.displayName,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(96.dp)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .height(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            val fraction = (totalMinutes / maxValue).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .clip(RoundedCornerShape(8.dp))
                    .background(vibe.color.copy(alpha = 0.85f))
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = "${totalMinutes.toInt()}m",
            style = MaterialTheme.typography.labelLarge,
            color = vibe.color
        )
    }
}

@Preview
@Composable
private fun VibeMoodChartPreview() {
    VibeCodingTheme {
        VibeMoodChart(
            data = listOf(
                VibeMoodPoint(
                    vibe = VibeType.DEEP_WORK,
                    mood = Mood.FOCUSED,
                    sessionCount = 5,
                    averageMinutes = 75f
                ),
                VibeMoodPoint(
                    vibe = VibeType.AI_PROMPTING,
                    mood = Mood.FLOW_STATE,
                    sessionCount = 4,
                    averageMinutes = 60f
                ),
                VibeMoodPoint(
                    vibe = VibeType.DEBUGGING,
                    mood = Mood.FRUSTRATED,
                    sessionCount = 3,
                    averageMinutes = 25f
                ),
                VibeMoodPoint(
                    vibe = VibeType.BRAINSTORMING,
                    mood = Mood.HIGH_ENERGY,
                    sessionCount = 2,
                    averageMinutes = 40f
                )
            )
        )
    }
}
