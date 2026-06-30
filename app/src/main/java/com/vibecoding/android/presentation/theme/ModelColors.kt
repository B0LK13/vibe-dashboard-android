package com.vibecoding.android.presentation.theme

import androidx.compose.ui.graphics.Color
import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.VibeType

val VibeType.color: Color
    get() = Color(colorHex)

val Mood.color: Color
    get() = Color(colorHex)
