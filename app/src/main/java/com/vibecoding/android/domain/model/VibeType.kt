package com.vibecoding.android.domain.model

enum class VibeType(
    val displayName: String,
    val colorHex: Long,
    val description: String
) {
    DEEP_WORK(
        displayName = "Deep Work",
        colorHex = 0xFFB967FF,
        description = "Uninterrupted, focused coding without AI assistance."
    ),
    AI_PROMPTING(
        displayName = "AI Prompting",
        colorHex = 0xFF00E5FF,
        description = "Driving implementation through LLM prompts and pair-programming."
    ),
    DEBUGGING(
        displayName = "Debugging",
        colorHex = 0xFFFFD600,
        description = "Investigating bugs, logs, and fixes."
    ),
    BRAINSTORMING(
        displayName = "Brainstorming",
        colorHex = 0xFF00FFB3,
        description = "Architecture, planning, and design exploration."
    ),
    LEARNING(
        displayName = "Learning",
        colorHex = 0xFFFF4081,
        description = "Reading docs, tutorials, or exploring new APIs."
    );

    companion object {
        fun fromOrdinal(ordinal: Int): VibeType = entries.getOrElse(ordinal) { DEEP_WORK }
    }
}
