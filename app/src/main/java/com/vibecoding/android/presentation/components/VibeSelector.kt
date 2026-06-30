package com.vibecoding.android.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vibecoding.android.R
import com.vibecoding.android.domain.model.VibeType
import com.vibecoding.android.presentation.theme.CardShape
import com.vibecoding.android.presentation.theme.VibeCodingTheme
import com.vibecoding.android.presentation.theme.color
import com.vibecoding.android.presentation.util.Haptics
import com.vibecoding.android.presentation.util.rememberHaptics

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VibeSelector(
    selectedVibe: VibeType,
    onVibeSelected: (VibeType) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        VibeType.entries.forEach { vibe ->
            VibeOption(
                vibe = vibe,
                selected = selectedVibe == vibe,
                onClick = { onVibeSelected(vibe) }
            )
        }
    }
}

@Composable
private fun VibeOption(
    vibe: VibeType,
    selected: Boolean,
    onClick: () -> Unit,
    haptics: Haptics = rememberHaptics()
) {
    val glowColor = vibe.color
    val backgroundBrush = if (selected) {
        Brush.verticalGradient(
            colors = listOf(
                glowColor.copy(alpha = 0.25f),
                glowColor.copy(alpha = 0.10f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                com.vibecoding.android.presentation.theme.GlassWhite,
                com.vibecoding.android.presentation.theme.GlassWhiteStrong
            )
        )
    }

    Box(
        modifier = Modifier
            .clip(CardShape)
            .background(backgroundBrush)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) glowColor.copy(alpha = 0.8f) else com.vibecoding.android.presentation.theme.GlassBorder,
                shape = CardShape
            )
            .noRippleClickable(onClick = {
                haptics.lightClick()
                onClick()
            })
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(glowColor.copy(alpha = 0.15f))
                    .border(
                        width = 1.dp,
                        color = glowColor.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = vibeIcon(vibe)),
                    contentDescription = vibe.displayName,
                    tint = glowColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = vibe.displayName,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun vibeIcon(vibe: VibeType): Int = when (vibe) {
    VibeType.DEEP_WORK -> R.drawable.ic_vibe_deep_work
    VibeType.AI_PROMPTING -> R.drawable.ic_vibe_ai_prompting
    VibeType.DEBUGGING -> R.drawable.ic_vibe_debugging
    VibeType.BRAINSTORMING -> R.drawable.ic_vibe_brainstorming
    VibeType.LEARNING -> R.drawable.ic_vibe_learning
}

@Preview
@Composable
private fun VibeSelectorPreview() {
    VibeCodingTheme {
        VibeSelector(
            selectedVibe = VibeType.DEEP_WORK,
            onVibeSelected = {}
        )
    }
}
