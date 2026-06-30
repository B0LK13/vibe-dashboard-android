package com.vibecoding.android.data.local.mapper

import com.vibecoding.android.data.local.entity.AiPromptEntity
import com.vibecoding.android.data.local.entity.GoalEntity
import com.vibecoding.android.data.local.entity.InsightEntity
import com.vibecoding.android.data.local.entity.SessionEntity
import com.vibecoding.android.domain.model.AiPrompt
import com.vibecoding.android.domain.model.Goal
import com.vibecoding.android.domain.model.GoalPeriod
import com.vibecoding.android.domain.model.Insight
import com.vibecoding.android.domain.model.InsightType
import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.ProductivityScore
import com.vibecoding.android.domain.model.PromptStrategy
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.VibeType
import java.time.Duration

fun SessionEntity.toDomain(): Session = Session(
    id = id,
    vibeType = VibeType.fromOrdinal(vibeTypeOrdinal),
    startedAt = startedAt,
    endedAt = endedAt,
    preSessionMood = preSessionMoodOrdinal?.let { Mood.fromOrdinal(it) },
    postSessionMood = postSessionMoodOrdinal?.let { Mood.fromOrdinal(it) },
    tags = tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    notes = notes,
    taskCompletionCount = taskCompletionCount,
    productivityScore = if (productivityScore != null) {
        ProductivityScore(
            score = productivityScore,
            focusWeight = focusWeight ?: 0f,
            durationWeight = durationWeight ?: 0f,
            completionWeight = completionWeight ?: 0f,
            moodBonus = moodBonus ?: 0f
        )
    } else null
)

fun Session.toEntity(): SessionEntity = SessionEntity(
    id = id,
    vibeTypeOrdinal = vibeType.ordinal,
    startedAt = startedAt,
    endedAt = endedAt,
    preSessionMoodOrdinal = preSessionMood?.ordinal,
    postSessionMoodOrdinal = postSessionMood?.ordinal,
    tags = tags.joinToString(","),
    notes = notes,
    taskCompletionCount = taskCompletionCount,
    productivityScore = productivityScore?.score,
    focusWeight = productivityScore?.focusWeight,
    durationWeight = productivityScore?.durationWeight,
    completionWeight = productivityScore?.completionWeight,
    moodBonus = productivityScore?.moodBonus
)

fun AiPromptEntity.toDomain(): AiPrompt = AiPrompt(
    id = id,
    sessionId = sessionId,
    title = title,
    promptText = promptText,
    strategy = PromptStrategy.entries.getOrElse(strategyOrdinal) { PromptStrategy.CUSTOM },
    outcome = outcome,
    createdAt = createdAt,
    isFavorite = isFavorite,
    tags = tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }
)

fun AiPrompt.toEntity(): AiPromptEntity = AiPromptEntity(
    id = id,
    sessionId = sessionId,
    title = title,
    promptText = promptText,
    strategyOrdinal = strategy.ordinal,
    outcome = outcome,
    createdAt = createdAt,
    isFavorite = isFavorite,
    tags = tags.joinToString(",")
)

fun GoalEntity.toDomain(): Goal = Goal(
    id = id,
    period = GoalPeriod.entries.getOrElse(periodOrdinal) { GoalPeriod.DAILY },
    targetDuration = Duration.ofSeconds(targetDurationSeconds),
    vibeType = vibeTypeOrdinal?.let { VibeType.fromOrdinal(it) },
    createdAt = createdAt,
    isActive = isActive
)

fun Goal.toEntity(): GoalEntity = GoalEntity(
    id = id,
    periodOrdinal = period.ordinal,
    targetDurationSeconds = targetDuration.seconds,
    vibeTypeOrdinal = vibeType?.ordinal,
    createdAt = createdAt,
    isActive = isActive
)

fun InsightEntity.toDomain(): Insight = Insight(
    id = id,
    title = title,
    description = description,
    type = InsightType.entries.getOrElse(typeOrdinal) { InsightType.PRODUCTIVITY },
    generatedAt = generatedAt,
    relatedVibe = relatedVibeOrdinal?.let { VibeType.fromOrdinal(it) },
    relatedMood = relatedMoodOrdinal?.let { Mood.fromOrdinal(it) }
)

fun Insight.toEntity(): InsightEntity = InsightEntity(
    id = id,
    title = title,
    description = description,
    typeOrdinal = type.ordinal,
    generatedAt = generatedAt,
    relatedVibeOrdinal = relatedVibe?.ordinal,
    relatedMoodOrdinal = relatedMood?.ordinal
)
