package com.vibecoding.android.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vibecoding.android.presentation.theme.CardShape
import com.vibecoding.android.presentation.theme.VibeCodingTheme
import com.vibecoding.android.presentation.theme.VibeTheme

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    glowColor: Color? = null,
    borderWidth: Dp = 1.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val extendedColors = VibeTheme.extendedColors
    val borderColor = glowColor?.copy(alpha = 0.4f) ?: extendedColors.glassBorder

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        extendedColors.glass,
                        extendedColors.glassStrong
                    )
                )
            )
            .border(
                width = borderWidth,
                color = borderColor,
                shape = CardShape
            )
            .padding(20.dp),
        content = content
    )
}

@Composable
fun GlowSurface(
    modifier: Modifier = Modifier,
    glowColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable BoxScope.() -> Unit
) {
    val extendedColors = VibeTheme.extendedColors

    Box(
        modifier = modifier
            .clip(CardShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.15f),
                        extendedColors.glass,
                        Color.Transparent
                    )
                )
            )
            .border(
                width = 1.dp,
                color = glowColor.copy(alpha = 0.25f),
                shape = CardShape
            )
            .padding(20.dp),
        content = content
    )
}

@Preview
@Composable
private fun GlassCardPreview() {
    VibeCodingTheme {
        GlassCard {
            Text(
                text = "Glassmorphism card",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Preview
@Composable
private fun GlowSurfacePreview() {
    VibeCodingTheme {
        GlowSurface {
            Text(
                text = "Glowing surface",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
