package com.vibecoding.android.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vibecoding.android.domain.model.Streak
import com.vibecoding.android.presentation.theme.ElectricBlue
import com.vibecoding.android.presentation.theme.MintGreen
import com.vibecoding.android.presentation.theme.NeonPurple
import com.vibecoding.android.presentation.theme.SolarYellow
import com.vibecoding.android.presentation.theme.VibeCodingTheme

@Composable
fun StreakCard(
    streak: Streak,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        glowColor = if (streak.currentStreakDays > 0) SolarYellow else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StreakMetric(
                value = streak.currentStreakDays.toString(),
                label = "Current Streak",
                color = SolarYellow
            )
            StreakMetric(
                value = streak.longestStreakDays.toString(),
                label = "Best Streak",
                color = ElectricBlue
            )
            StreakMetric(
                value = streak.totalSessions.toString(),
                label = "Total Sessions",
                color = MintGreen
            )
            StreakMetric(
                value = "${streak.totalDurationMinutes / 60}",
                label = "Hours",
                color = NeonPurple
            )
        }
    }
}

@Composable
private fun StreakMetric(
    value: String,
    label: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AnimatedContent(
            targetState = value,
            label = "streak_metric_value",
            transitionSpec = {
                androidx.compose.animation.fadeIn(animationSpec = tween(200)) togetherWith
                    androidx.compose.animation.fadeOut(animationSpec = tween(200))
            }
        ) { targetValue ->
            Text(
                text = targetValue,
                style = MaterialTheme.typography.headlineMedium,
                color = color
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun FlameBadge(
    streakDays: Int,
    modifier: Modifier = Modifier
) {
    val pulse by rememberInfiniteTransition(label = "flame_pulse").animateFloat(
        initialValue = 1f,
        targetValue = if (streakDays > 0) 1.15f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_pulse_scale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .scale(pulse)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SolarYellow.copy(alpha = 0.3f),
                            Color.Transparent
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Whatshot,
                contentDescription = "Streak",
                modifier = Modifier.size(36.dp),
                tint = if (streakDays > 0) SolarYellow else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = if (streakDays > 0) "$streakDays day streak" else "Start a streak",
            style = MaterialTheme.typography.labelLarge,
            color = if (streakDays > 0) SolarYellow else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Preview
@Composable
private fun StreakSectionPreview() {
    VibeCodingTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StreakCard(
                streak = Streak(
                    currentStreakDays = 5,
                    longestStreakDays = 12,
                    lastSessionDate = java.time.LocalDate.now(),
                    totalSessions = 42,
                    totalDurationMinutes = 2580
                )
            )
            FlameBadge(streakDays = 5)
        }
    }
}
