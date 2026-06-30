package com.vibecoding.android.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vibecoding.android.presentation.theme.GlassBorder
import com.vibecoding.android.presentation.theme.GlassWhite
import com.vibecoding.android.presentation.theme.GlassWhiteStrong
import com.vibecoding.android.presentation.theme.SolarYellow
import com.vibecoding.android.presentation.theme.VibeCodingTheme
import com.vibecoding.android.presentation.viewmodel.Achievement

@Composable
fun AchievementCard(
    achievement: Achievement,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (achievement.isUnlocked) 1f else 0.95f,
        label = "achievement_scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (achievement.isUnlocked) 1f else 0.5f,
        label = "achievement_alpha"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .alpha(alpha)
            .clip(com.vibecoding.android.presentation.theme.CardShape)
            .background(
                if (achievement.isUnlocked) {
                    Brush.verticalGradient(
                        colors = listOf(
                            SolarYellow.copy(alpha = 0.15f),
                            GlassWhiteStrong
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(GlassWhite, GlassWhiteStrong)
                    )
                }
            )
            .border(
                width = 1.dp,
                color = if (achievement.isUnlocked) SolarYellow.copy(alpha = 0.5f) else GlassBorder,
                shape = com.vibecoding.android.presentation.theme.CardShape
            )
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (achievement.isUnlocked) SolarYellow.copy(alpha = 0.2f) else Color.Transparent
                    )
                    .border(
                        width = 1.dp,
                        color = if (achievement.isUnlocked) SolarYellow.copy(alpha = 0.5f) else GlassBorder,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (achievement.isUnlocked) Icons.Default.Star else Icons.Default.Lock,
                    contentDescription = null,
                    tint = if (achievement.isUnlocked) SolarYellow else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.size(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = achievement.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = achievement.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

@Preview
@Composable
private fun AchievementCardPreview() {
    VibeCodingTheme {
        Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)) {
            AchievementCard(
                achievement = Achievement(
                    id = "unlocked",
                    title = "On Fire",
                    description = "Maintain a 3-day streak.",
                    isUnlocked = true
                )
            )
            AchievementCard(
                achievement = Achievement(
                    id = "locked",
                    title = "Centurion",
                    description = "Log 100 hours of vibe coding.",
                    isUnlocked = false
                )
            )
        }
    }
}
