package com.vibecoding.android.domain.model

/**
 * Pure, Android-free snapshot rendered by the Glance home-screen widget: today's
 * focused minutes and the current focus streak. Computed by
 * [com.vibecoding.android.domain.usecase.GetFocusWidgetSnapshotUseCase].
 */
data class FocusWidgetSnapshot(
    val todayMinutes: Long,
    val currentStreak: Int
)
