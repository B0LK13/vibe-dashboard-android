package com.vibecoding.android.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vibecoding.android.presentation.theme.ElectricBlue
import com.vibecoding.android.presentation.theme.GlassBorder
import com.vibecoding.android.presentation.theme.GlassWhite
import com.vibecoding.android.presentation.theme.MintGreen
import com.vibecoding.android.presentation.theme.NeonPurple
import com.vibecoding.android.presentation.theme.VibeCodingTheme
import com.vibecoding.android.presentation.viewmodel.HeatmapDay
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActivityHeatmap(
    data: List<HeatmapDay>,
    modifier: Modifier = Modifier,
    accentColor: Color = NeonPurple
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Activity Heatmap",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Last 90 days of vibe coding",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.Start),
            verticalArrangement = Arrangement.spacedBy(3.dp),
            maxItemsInEachRow = 14
        ) {
            data.forEach { day ->
                HeatmapCell(day = day, accentColor = accentColor)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Less",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            (0..4).forEach { level ->
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            heatmapColor(
                                intensity = level / 4f,
                                baseColor = accentColor,
                                emptyColor = GlassWhite
                            )
                        )
                        .border(
                            width = 0.5.dp,
                            color = GlassBorder,
                            shape = RoundedCornerShape(3.dp)
                        )
                )
            }
            Text(
                text = "More",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HeatmapCell(
    day: HeatmapDay,
    accentColor: Color
) {
    Box(
        modifier = Modifier
            .size(18.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(
                heatmapColor(
                    intensity = day.intensity,
                    baseColor = accentColor,
                    emptyColor = GlassWhite
                )
            )
            .border(
                width = 0.5.dp,
                color = GlassBorder,
                shape = RoundedCornerShape(4.dp)
            )
    )
}

private fun heatmapColor(intensity: Float, baseColor: Color, emptyColor: Color): Color {
    return when {
        intensity <= 0.05f -> emptyColor
        intensity < 0.25f -> baseColor.copy(alpha = 0.25f)
        intensity < 0.5f -> baseColor.copy(alpha = 0.45f)
        intensity < 0.75f -> baseColor.copy(alpha = 0.7f)
        else -> baseColor.copy(alpha = 0.95f)
    }
}

@Preview
@Composable
private fun ActivityHeatmapPreview() {
    VibeCodingTheme {
        val data = (0..89).map { dayOffset ->
            val intensity = when {
                dayOffset % 7 == 0 -> 0.9f
                dayOffset % 5 == 0 -> 0.5f
                dayOffset % 3 == 0 -> 0.25f
                else -> 0f
            }
            HeatmapDay(
                date = LocalDate.now().minusDays(dayOffset.toLong()),
                totalMinutes = (intensity * 120).toInt(),
                intensity = intensity
            )
        }.reversed()

        ActivityHeatmap(data = data)
    }
}
