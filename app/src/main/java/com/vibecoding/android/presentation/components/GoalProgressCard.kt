package com.vibecoding.android.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vibecoding.android.domain.model.Goal
import com.vibecoding.android.domain.model.GoalPeriod
import com.vibecoding.android.domain.model.GoalProgress
import com.vibecoding.android.domain.model.VibeType
import com.vibecoding.android.presentation.theme.ButtonShape
import com.vibecoding.android.presentation.theme.CardShape
import com.vibecoding.android.presentation.theme.MintGreen
import com.vibecoding.android.presentation.theme.VibeCodingTheme
import com.vibecoding.android.presentation.theme.color
import com.vibecoding.android.presentation.util.Haptics
import com.vibecoding.android.presentation.util.rememberHaptics
import java.time.Duration

@Composable
fun GoalProgressCard(
    progress: GoalProgress,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    haptics: Haptics = rememberHaptics()
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.percentage.coerceIn(0f, 1f),
        label = "goal_progress"
    )
    val accentColor = progress.goal.vibeType?.color ?: MintGreen

    GlassCard(
        modifier = modifier,
        glowColor = if (progress.isCompleted) accentColor else null
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = goalTitle(progress),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = goalSubtitle(progress),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                if (progress.isCompleted) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Completed",
                        tint = accentColor,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }

                IconButton(onClick = {
                    haptics.heavyImpact()
                    onDelete()
                }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete goal",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(ButtonShape),
                color = accentColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${formatDuration(progress.currentDuration)} / ${formatDuration(progress.goal.targetDuration)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${(animatedProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = accentColor
                )
            }
        }
    }
}

private fun goalTitle(progress: GoalProgress): String {
    val period = when (progress.goal.period) {
        GoalPeriod.DAILY -> "Daily"
        GoalPeriod.WEEKLY -> "Weekly"
    }
    val vibe = progress.goal.vibeType?.displayName ?: "All vibes"
    return "$period · $vibe"
}

private fun goalSubtitle(progress: GoalProgress): String {
    return if (progress.isCompleted) "Goal crushed!" else "${progress.sessionsCompleted} sessions logged"
}

private fun formatDuration(duration: Duration): String {
    val hours = duration.toHours()
    val minutes = duration.toMinutes() % 60
    return when {
        hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
        hours > 0 -> "${hours}h"
        else -> "${minutes}m"
    }
}

@Preview
@Composable
private fun GoalProgressCardPreview() {
    VibeCodingTheme {
        GoalProgressCard(
            progress = GoalProgress(
                goal = Goal(
                    period = GoalPeriod.DAILY,
                    targetDuration = Duration.ofMinutes(90),
                    vibeType = VibeType.DEEP_WORK
                ),
                currentDuration = Duration.ofMinutes(63),
                periodStart = java.time.LocalDate.now(),
                periodEnd = java.time.LocalDate.now(),
                sessionsCompleted = 2
            ),
            onDelete = {}
        )
    }
}
