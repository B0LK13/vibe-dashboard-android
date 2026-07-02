package com.vibecoding.android.data.sync

enum class EntityType {
    SESSION,
    GOAL,
    AI_PROMPT,
    INSIGHT,
    PROJECT,
    NOTE,
    BLOCKER,
    BUILD_EVENT,
    OBJECTIVE
}

enum class MutationType {
    CREATE,
    UPDATE,
    DELETE,
    COMPLETE
}
