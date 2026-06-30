package com.vibecoding.android.domain.model

enum class Mood(
    val displayName: String,
    val colorHex: Long,
    val energyLevel: Int
) {
    FLOW_STATE(
        displayName = "Flow State",
        colorHex = 0xFF00E5FF,
        energyLevel = 5
    ),
    HIGH_ENERGY(
        displayName = "High Energy",
        colorHex = 0xFF00FFB3,
        energyLevel = 4
    ),
    FOCUSED(
        displayName = "Focused",
        colorHex = 0xFF7C4DFF,
        energyLevel = 3
    ),
    TIRED(
        displayName = "Tired",
        colorHex = 0xFF94A3B8,
        energyLevel = 2
    ),
    FRUSTRATED(
        displayName = "Frustrated",
        colorHex = 0xFFFF4081,
        energyLevel = 1
    ),
    ENERGIZED(
        displayName = "Energized",
        colorHex = 0xFFFFAB40,
        energyLevel = 4
    );

    companion object {
        fun fromOrdinal(ordinal: Int): Mood = entries.getOrElse(ordinal) { FOCUSED }
    }
}
