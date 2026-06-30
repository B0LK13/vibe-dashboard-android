package com.vibecoding.android.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.vibecoding.android.presentation.theme.ChipShape

@Composable
fun VibeChip(
    label: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    selected: Boolean = false,
    onClick: () -> Unit = {}
) {
    val backgroundColor = if (selected) color.copy(alpha = 0.25f) else color.copy(alpha = 0.12f)
    val borderColor = if (selected) color.copy(alpha = 0.8f) else color.copy(alpha = 0.3f)

    Box(
        modifier = modifier
            .clip(ChipShape)
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = ChipShape
            )
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .noRippleClickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else color
        )
    }
}
