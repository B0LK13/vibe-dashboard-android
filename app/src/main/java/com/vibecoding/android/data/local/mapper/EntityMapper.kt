package com.vibecoding.android.data.local.mapper

import com.vibecoding.android.data.local.entity.AiPromptEntity
import com.vibecoding.android.data.local.entity.BlockerEntity
import com.vibecoding.android.data.local.entity.BuildEventEntity
import com.vibecoding.android.data.local.entity.GoalEntity
import com.vibecoding.android.data.local.entity.InsightEntity
import com.vibecoding.android.data.local.entity.NoteEntity
import com.vibecoding.android.data.local.entity.ObjectiveEntity
import com.vibecoding.android.data.local.entity.ProjectEntity
import com.vibecoding.android.data.local.entity.SessionEntity
import com.vibecoding.android.data.local.entity.TelemetryEventEntity
import com.vibecoding.android.domain.model.AiPrompt
import com.vibecoding.android.domain.model.Blocker
import com.vibecoding.android.domain.model.BlockerCategory
import com.vibecoding.android.domain.model.BuildEvent
import com.vibecoding.android.domain.model.BuildOutcome
import com.vibecoding.android.domain.model.BuildType
import com.vibecoding.android.domain.model.Goal
import com.vibecoding.android.domain.model.GoalPeriod
import com.vibecoding.android.domain.model.Insight
import com.vibecoding.android.domain.model.InsightType
import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.Note
import com.vibecoding.android.domain.model.NoteType
import com.vibecoding.android.domain.model.Objective
import com.vibecoding.android.domain.model.ObjectivePriority
import com.vibecoding.android.domain.model.ObjectiveStatus
import com.vibecoding.android.domain.model.ProductivityScore
import com.vibecoding.android.domain.model.Project
import com.vibecoding.android.domain.model.ProjectStatus
import com.vibecoding.android.domain.model.PromptStrategy
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.TelemetryEvent
import com.vibecoding.android.domain.model.TelemetrySource
import com.vibecoding.android.domain.model.VibeType
import java.time.Duration
import java.time.Instant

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
    } else null,
    projectId = projectId,
    startedAtMonotonicMs = startedAtMonotonicMs,
    lastResumeAtMonotonicMs = lastResumeAtMonotonicMs,
    elapsedBeforePauseMs = elapsedBeforePauseMs,
    isPaused = isPaused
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
    moodBonus = productivityScore?.moodBonus,
    projectId = projectId,
    startedAtMonotonicMs = startedAtMonotonicMs,
    lastResumeAtMonotonicMs = lastResumeAtMonotonicMs,
    elapsedBeforePauseMs = elapsedBeforePauseMs,
    isPaused = isPaused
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
    tags = tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    rating = rating,
    usesCount = usesCount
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
    tags = tags.joinToString(","),
    rating = rating,
    usesCount = usesCount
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

fun ProjectEntity.toDomain(): Project = Project(
    id = id,
    name = name,
    description = description,
    packageName = packageName,
    status = ProjectStatus.entries.getOrElse(statusOrdinal) { ProjectStatus.ACTIVE },
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Project.toEntity(): ProjectEntity = ProjectEntity(
    id = id,
    name = name,
    description = description,
    packageName = packageName,
    statusOrdinal = status.ordinal,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun NoteEntity.toDomain(): Note = Note(
    id = id,
    title = title,
    content = content,
    type = NoteType.entries.getOrElse(typeOrdinal) { NoteType.GENERAL },
    tags = tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    projectId = projectId,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Note.toEntity(): NoteEntity = NoteEntity(
    id = id,
    title = title,
    content = content,
    typeOrdinal = type.ordinal,
    tags = tags.joinToString(","),
    projectId = projectId,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun BlockerEntity.toDomain(): Blocker = Blocker(
    id = id,
    sessionId = sessionId,
    category = BlockerCategory.entries.getOrElse(categoryOrdinal) { BlockerCategory.UNKNOWN },
    description = description,
    timeLostMinutes = timeLostMinutes,
    createdAt = createdAt
)

fun Blocker.toEntity(): BlockerEntity = BlockerEntity(
    id = id,
    sessionId = sessionId,
    categoryOrdinal = category.ordinal,
    description = description,
    timeLostMinutes = timeLostMinutes,
    createdAt = createdAt
)

fun BuildEventEntity.toDomain(): BuildEvent = BuildEvent(
    id = id,
    projectId = projectId,
    outcome = BuildOutcome.entries.getOrElse(outcomeOrdinal) { BuildOutcome.SUCCESS },
    type = BuildType.entries.getOrElse(typeOrdinal) { BuildType.BUILD },
    durationMs = durationMs,
    notes = notes,
    createdAt = createdAt
)

fun BuildEvent.toEntity(): BuildEventEntity = BuildEventEntity(
    id = id,
    projectId = projectId,
    outcomeOrdinal = outcome.ordinal,
    typeOrdinal = type.ordinal,
    durationMs = durationMs,
    notes = notes,
    createdAt = createdAt
)

fun ObjectiveEntity.toDomain(): Objective = Objective(
    id = id,
    projectId = projectId,
    title = title,
    description = description,
    status = ObjectiveStatus.entries.getOrElse(statusOrdinal) { ObjectiveStatus.NOT_STARTED },
    priority = ObjectivePriority.entries.getOrElse(priorityOrdinal) { ObjectivePriority.LOW },
    targetDate = targetDate,
    completedAt = completedAt,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Objective.toEntity(): ObjectiveEntity = ObjectiveEntity(
    id = id,
    projectId = projectId,
    title = title,
    description = description,
    statusOrdinal = status.ordinal,
    priorityOrdinal = priority.ordinal,
    targetDate = targetDate,
    completedAt = completedAt,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun TelemetryEventEntity.toDomain(): TelemetryEvent = TelemetryEvent(
    id = id,
    timestamp = Instant.ofEpochMilli(timestampEpochMillis),
    source = TelemetrySource.valueOf(source),
    type = type,
    repoPath = repoPath,
    projectId = projectId,
    durationMs = durationMs,
    status = status,
    title = title,
    summary = summary,
    payloadJson = payloadJson
)

fun TelemetryEvent.toEntity(): TelemetryEventEntity = TelemetryEventEntity(
    id = id,
    timestampEpochMillis = timestamp.toEpochMilli(),
    source = source.name,
    type = type,
    repoPath = repoPath,
    projectId = projectId,
    durationMs = durationMs,
    status = status,
    title = title,
    summary = summary,
    payloadJson = payloadJson,
    processed = false
)
