package com.vibecoding.android.domain.usecase

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.repository.AiPromptRepository
import com.vibecoding.android.domain.repository.BlockerRepository
import com.vibecoding.android.domain.repository.BuildEventRepository
import com.vibecoding.android.domain.repository.ExportWriter
import com.vibecoding.android.domain.repository.GoalRepository
import com.vibecoding.android.domain.repository.InsightRepository
import com.vibecoding.android.domain.repository.NoteRepository
import com.vibecoding.android.domain.repository.ObjectiveRepository
import com.vibecoding.android.domain.repository.ProjectRepository
import com.vibecoding.android.domain.repository.SessionRepository
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.Instant
import javax.inject.Inject

/**
 * Result of exporting all local Vibe Dashboard data to JSON.
 */
data class ExportResult(
    val uri: String,
    val recordCounts: Map<String, Int>
)

private data class VibeExport(
    val exportedAt: String = Instant.now().toString(),
    val sessions: List<Session>,
    val projects: List<com.vibecoding.android.domain.model.Project>,
    val prompts: List<com.vibecoding.android.domain.model.AiPrompt>,
    val notes: List<com.vibecoding.android.domain.model.Note>,
    val blockers: List<com.vibecoding.android.domain.model.Blocker>,
    val buildEvents: List<com.vibecoding.android.domain.model.BuildEvent>,
    val goals: List<com.vibecoding.android.domain.model.Goal>,
    val insights: List<com.vibecoding.android.domain.model.Insight>,
    val objectives: List<com.vibecoding.android.domain.model.Objective>
)

/**
 * Exports all local data to a JSON file via [ExportWriter].
 */
class ExportDataUseCase @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val projectRepository: ProjectRepository,
    private val promptRepository: AiPromptRepository,
    private val noteRepository: NoteRepository,
    private val blockerRepository: BlockerRepository,
    private val buildEventRepository: BuildEventRepository,
    private val goalRepository: GoalRepository,
    private val insightRepository: InsightRepository,
    private val objectiveRepository: ObjectiveRepository,
    private val exportWriter: ExportWriter
) {

    private val gson: Gson = GsonBuilder()
        .registerTypeAdapter(Instant::class.java, InstantTypeAdapter())
        .registerTypeAdapter(Duration::class.java, DurationTypeAdapter())
        .setPrettyPrinting()
        .create()

    suspend operator fun invoke(): ExportResult {
        val sessions = sessionRepository.getAllSessionsStream().first()
        val projects = projectRepository.getAllProjectsStream().first()
        val prompts = promptRepository.getAllPromptsStream().first()
        val notes = noteRepository.getAllNotesStream().first()
        val blockers = blockerRepository.getAllBlockersStream().first()
        val buildEvents = buildEventRepository.getAllBuildEventsStream().first()
        val goals = goalRepository.getActiveGoalsStream().first()
        val insights = insightRepository.getAllInsightsStream().first()
        val objectives = objectiveRepository.getAllObjectivesStream().first()

        val export = VibeExport(
            sessions = sessions,
            projects = projects,
            prompts = prompts,
            notes = notes,
            blockers = blockers,
            buildEvents = buildEvents,
            goals = goals,
            insights = insights,
            objectives = objectives
        )

        val json = gson.toJson(export)
        val uri = exportWriter.write(json)

        return ExportResult(
            uri = uri,
            recordCounts = mapOf(
                "sessions" to sessions.size,
                "projects" to projects.size,
                "prompts" to prompts.size,
                "notes" to notes.size,
                "blockers" to blockers.size,
                "buildEvents" to buildEvents.size,
                "goals" to goals.size,
                "insights" to insights.size,
                "objectives" to objectives.size
            )
        )
    }

    private class InstantTypeAdapter : TypeAdapter<Instant>() {
        override fun write(out: JsonWriter, value: Instant?) {
            out.value(value?.toString())
        }

        override fun read(`in`: JsonReader): Instant {
            return Instant.parse(`in`.nextString())
        }
    }

    private class DurationTypeAdapter : TypeAdapter<Duration>() {
        override fun write(out: JsonWriter, value: Duration?) {
            out.value(value?.toString())
        }

        override fun read(`in`: JsonReader): Duration {
            return Duration.parse(`in`.nextString())
        }
    }
}
