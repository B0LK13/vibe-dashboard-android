package com.vibecoding.android.domain.usecase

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
import com.vibecoding.android.domain.model.Note
import com.vibecoding.android.domain.model.NoteType
import com.vibecoding.android.domain.model.ProductivityScore
import com.vibecoding.android.domain.model.Project
import com.vibecoding.android.domain.model.ProjectStatus
import com.vibecoding.android.domain.model.PromptStrategy
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.VibeType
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
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class ExportDataUseCaseTest {

    private val sessionRepository: SessionRepository = mockk(relaxed = true)
    private val projectRepository: ProjectRepository = mockk(relaxed = true)
    private val promptRepository: AiPromptRepository = mockk(relaxed = true)
    private val noteRepository: NoteRepository = mockk(relaxed = true)
    private val blockerRepository: BlockerRepository = mockk(relaxed = true)
    private val buildEventRepository: BuildEventRepository = mockk(relaxed = true)
    private val goalRepository: GoalRepository = mockk(relaxed = true)
    private val insightRepository: InsightRepository = mockk(relaxed = true)
    private val objectiveRepository: ObjectiveRepository = mockk(relaxed = true)
    private val fakeWriter = FakeExportWriter()

    private val useCase = ExportDataUseCase(
        sessionRepository = sessionRepository,
        projectRepository = projectRepository,
        promptRepository = promptRepository,
        noteRepository = noteRepository,
        blockerRepository = blockerRepository,
        buildEventRepository = buildEventRepository,
        goalRepository = goalRepository,
        insightRepository = insightRepository,
        objectiveRepository = objectiveRepository,
        exportWriter = fakeWriter
    )

    @Test
    fun `export writes all local data as JSON`() = runTest {
        every { sessionRepository.getAllSessionsStream() } returns flowOf(listOf(sampleSession()))
        every { projectRepository.getAllProjectsStream() } returns flowOf(listOf(sampleProject()))
        every { promptRepository.getAllPromptsStream() } returns flowOf(listOf(samplePrompt()))
        every { noteRepository.getAllNotesStream() } returns flowOf(listOf(sampleNote()))
        every { blockerRepository.getAllBlockersStream() } returns flowOf(listOf(sampleBlocker()))
        every { buildEventRepository.getAllBuildEventsStream() } returns flowOf(listOf(sampleBuildEvent()))
        every { goalRepository.getActiveGoalsStream() } returns flowOf(listOf(sampleGoal()))
        every { insightRepository.getAllInsightsStream() } returns flowOf(listOf(sampleInsight()))
        every { objectiveRepository.getAllObjectivesStream() } returns flowOf(listOf(sampleObjective()))

        val result = useCase()

        assertTrue(fakeWriter.lastContent.contains(""""sessions"""))
        assertTrue(fakeWriter.lastContent.contains(""""projects"""))
        assertTrue(fakeWriter.lastContent.contains(""""prompts"""))
        assertTrue(fakeWriter.lastContent.contains(""""notes"""))
        assertTrue(fakeWriter.lastContent.contains(""""blockers"""))
        assertTrue(fakeWriter.lastContent.contains(""""buildEvents"""))
        assertTrue(fakeWriter.lastContent.contains(""""goals"""))
        assertTrue(fakeWriter.lastContent.contains(""""insights"""))
        assertTrue(fakeWriter.lastContent.contains(""""objectives"""))
        assertEquals(9, result.recordCounts.size)
        assertEquals("file:///fake/export.json", result.uri)
    }

    @Test
    fun `empty data exports empty collections`() = runTest {
        every { sessionRepository.getAllSessionsStream() } returns flowOf(emptyList())
        every { projectRepository.getAllProjectsStream() } returns flowOf(emptyList())
        every { promptRepository.getAllPromptsStream() } returns flowOf(emptyList())
        every { noteRepository.getAllNotesStream() } returns flowOf(emptyList())
        every { blockerRepository.getAllBlockersStream() } returns flowOf(emptyList())
        every { buildEventRepository.getAllBuildEventsStream() } returns flowOf(emptyList())
        every { goalRepository.getActiveGoalsStream() } returns flowOf(emptyList())
        every { insightRepository.getAllInsightsStream() } returns flowOf(emptyList())
        every { objectiveRepository.getAllObjectivesStream() } returns flowOf(emptyList())

        val result = useCase()

        assertTrue(fakeWriter.lastContent.contains(""""sessions": []"""))
        assertEquals(0, result.recordCounts["sessions"])
    }

    private fun sampleSession() = Session(
        id = 1L,
        vibeType = VibeType.DEEP_WORK,
        startedAt = Instant.EPOCH,
        endedAt = Instant.EPOCH.plusSeconds(3600),
        productivityScore = ProductivityScore(score = 80, focusWeight = 30f, durationWeight = 35f, completionWeight = 5f, moodBonus = 2f)
    )

    private fun sampleProject() = Project(
        id = 1L,
        name = "Vibe Dashboard",
        description = "Android companion",
        packageName = "com.vibecoding.android",
        status = ProjectStatus.ACTIVE,
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH
    )

    private fun samplePrompt() = AiPrompt(
        id = 1L,
        title = "Refactor",
        promptText = "Refactor this code",
        strategy = PromptStrategy.REFACTORING,
        rating = 5
    )

    private fun sampleNote() = Note(
        id = 1L,
        title = "ADR",
        content = "Use Room",
        type = NoteType.ADR
    )

    private fun sampleBlocker() = Blocker(
        id = 1L,
        sessionId = 1L,
        category = BlockerCategory.BUILD_ERROR,
        timeLostMinutes = 10
    )

    private fun sampleBuildEvent() = BuildEvent(
        id = 1L,
        projectId = 1L,
        outcome = BuildOutcome.SUCCESS,
        type = BuildType.BUILD,
        durationMs = 12_000L
    )

    private fun sampleGoal() = Goal(
        id = 1L,
        period = GoalPeriod.DAILY,
        targetDuration = Duration.ofMinutes(60)
    )

    private fun sampleInsight() = Insight(
        id = 1L,
        title = "Power Vibe",
        description = "Deep Work scores highest.",
        type = InsightType.VIBE
    )

    private fun sampleObjective() = com.vibecoding.android.domain.model.Objective(
        id = 1L,
        projectId = 1L,
        title = "Ship MVP",
        description = "Complete core features",
        status = com.vibecoding.android.domain.model.ObjectiveStatus.IN_PROGRESS,
        priority = com.vibecoding.android.domain.model.ObjectivePriority.HIGH
    )

    private class FakeExportWriter : ExportWriter {
        var lastContent = ""

        override suspend fun write(content: String): String {
            lastContent = content
            return "file:///fake/export.json"
        }
    }
}
