package com.vibecoding.android.domain.model

import java.time.LocalDate

data class TelemetrySummary(
    val date: LocalDate,
    val commitsToday: Int,
    val filesChangedToday: Int,
    val insertionsToday: Int,
    val deletionsToday: Int,
    val buildsSucceededToday: Int,
    val buildsFailedToday: Int,
    val deploysToday: Int,
    val aiPromptsToday: Int
)
