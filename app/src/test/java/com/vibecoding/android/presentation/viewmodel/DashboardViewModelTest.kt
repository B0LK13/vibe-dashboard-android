package com.vibecoding.android.presentation.viewmodel

import com.vibecoding.android.data.ai.router.Tier
import com.vibecoding.android.domain.model.Insight
import com.vibecoding.android.domain.model.InsightType
import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.ProductivityScore
import com.vibecoding.android.domain.model.Project
import com.vibecoding.android.domain.model.ProjectStatus
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.TelemetrySummary
import com.vibecoding.android.domain.model.VibeType
import com.vibecoding.android.domain.model.WeeklyTrend
import com.vibecoding.android.domain.repository.InsightRepository
import com.vibecoding.android.domain.repository.ProjectRepository
import com.vibecoding.android.domain.repository.SessionRepository
import com.vibecoding.android.domain.usecase.BlockerAnalytics
import com.vibecoding.android.domain.usecase.BlockerAnalyticsUseCase
import com.vibecoding.android.domain.usecase.BuildHealthSummary
import com.vibecoding.android.domain.usecase.ExportDataUseCase
import com.vibecoding.android.domain.usecase.ExportResult
import com.vibecoding.android.domain.usecase.GenerateMorningBriefUseCase
import com.vibecoding.android.domain.usecase.GetProjectObjectiveSummaryUseCase
import com.vibecoding.android.domain.usecase.GetTelemetrySummaryUseCase
import com.vibecoding.android.domain.usecase.GetWeeklyTrendsUseCase
import com.vibecoding.android.domain.usecase.MarkMorningBriefShownUseCase
import com.vibecoding.android.domain.usecase.ObjectiveSummary
import com.vibecoding.android.domain.usecase.ProjectHealthUseCase
import com.vibecoding.android.domain.usecase.RegenerateInsightsUseCase
import com.vibecoding.android.domain.usecase.ShouldShowMorningBriefUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Duration
import java.time.Instant
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val sessionRepository: SessionRepository = mockk(relaxed = true)
    private val projectRepository: ProjectRepository = mockk(relaxed = true)
    private val insightRepository: InsightRepository = mockk(relaxed = true)
    private val regenerateInsightsUseCase: RegenerateInsightsUseCase = mockk(relaxed = true)
    private val generateMorningBriefUseCase: GenerateMorningBriefUseCase = mockk(relaxed = true)
    private val blockerAnalyticsUseCase: BlockerAnalyticsUseCase = mockk(relaxed = true)
    private val projectHealthUseCase: ProjectHealthUseCase = mockk(relaxed = true)
    private val shouldShowMorningBriefUseCase: ShouldShowMorningBriefUseCase = mockk(relaxed = true)
    private val markMorningBriefShownUseCase: MarkMorningBriefShownUseCase = mockk(relaxed = true)
    private val exportDataUseCase: ExportDataUseCase = mockk(relaxed = true)
    private val getProjectObjectiveSummaryUseCase: GetProjectObjectiveSummaryUseCase = mockk(relaxed = true)
    private val getWeeklyTrendsUseCase: GetWeeklyTrendsUseCase = mockk(relaxed = true)
    private val getTelemetrySummaryUseCase: GetTelemetrySummaryUseCase = mockk(relaxed = true)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { sessionRepository.getAllSessionsStream() } returns flowOf(emptyList())
        every { projectRepository.getActiveProjectsStream() } returns flowOf(emptyList())
        every { insightRepository.getUnreadCountStream() } returns flowOf(0)
        every { insightRepository.getUnreadInsightsStream(any()) } returns flowOf(emptyList())
        every { blockerAnalyticsUseCase.invoke() } returns flowOf(BlockerAnalytics(
            totalBlockers = 0,
            totalTimeLostMinutes = 0,
            topCategory = null,
            topCategoryTimeLostMinutes = 0,
            causes = emptyList()
        ))
        every { projectHealthUseCase(any()) } returns flowOf(BuildHealthSummary(
            overallScore = 100,
            projectHealth = emptyList(),
            totalBuilds = 0,
            failedBuilds = 0
        ))
        every { getProjectObjectiveSummaryUseCase.invoke() } returns flowOf(ObjectiveSummary(
            total = 0,
            byStatus = emptyMap(),
            completionPercentage = 0f
        ))
        coEvery { generateMorningBriefUseCase(any()) } returns GenerateMorningBriefUseCase.MorningBrief("Good morning", Tier.LOCAL)
        coEvery { shouldShowMorningBriefUseCase() } returns false
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): DashboardViewModel {
        return DashboardViewModel(
            sessionRepository = sessionRepository,
            projectRepository = projectRepository,
            insightRepository = insightRepository,
            regenerateInsightsUseCase = regenerateInsightsUseCase,
            generateMorningBriefUseCase = generateMorningBriefUseCase,
            blockerAnalyticsUseCase = blockerAnalyticsUseCase,
            projectHealthUseCase = projectHealthUseCase,
            shouldShowMorningBriefUseCase = shouldShowMorningBriefUseCase,
            markMorningBriefShownUseCase = markMorningBriefShownUseCase,
            exportDataUseCase = exportDataUseCase,
            getProjectObjectiveSummaryUseCase = getProjectObjectiveSummaryUseCase,
            getWeeklyTrendsUseCase = getWeeklyTrendsUseCase,
            getTelemetrySummaryUseCase = getTelemetrySummaryUseCase
        )
    }

    @Test
    fun `loadDashboard computes productivity summary from sessions`() = runTest(testDispatcher) {
        val sessions = listOf(
            sampleSession(duration = Duration.ofMinutes(45), score = 80),
            sampleSession(duration = Duration.ofMinutes(30), score = 60)
        )
        every { sessionRepository.getAllSessionsStream() } returns flowOf(sessions)

        val viewModel = createViewModel()
        advanceUntilIdle()

        val summary = viewModel.uiState.value.productivitySummary
        assertEquals(2, summary.totalSessions)
        assertEquals(70, summary.averageScore)
        assertEquals(75L, summary.totalDuration.toMinutes())
    }

    @Test
    fun `loadDashboard populates weekly trends`() = runTest(testDispatcher) {
        val sessions = listOf(
            sampleSession(duration = Duration.ofMinutes(45), score = 80),
            sampleSession(duration = Duration.ofMinutes(30), score = 60)
        )
        val expectedTrends = listOf(
            WeeklyTrend(
                weekStart = LocalDate.now(),
                totalSessions = 2,
                totalDurationMinutes = 75,
                averageScore = 70,
                bestDay = "Monday"
            )
        )
        every { sessionRepository.getAllSessionsStream() } returns flowOf(sessions)
        every { getWeeklyTrendsUseCase(sessions) } returns expectedTrends

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(expectedTrends, viewModel.uiState.value.weeklyTrends)
    }

    @Test
    fun `loadDashboard shows objective summary`() = runTest(testDispatcher) {
        val objectiveSummary = ObjectiveSummary(
            total = 4,
            byStatus = mapOf(com.vibecoding.android.domain.model.ObjectiveStatus.DONE to 2),
            completionPercentage = 0.5f
        )
        every { getProjectObjectiveSummaryUseCase.invoke() } returns flowOf(objectiveSummary)

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(4, viewModel.uiState.value.objectiveSummary.total)
        assertEquals(0.5f, viewModel.uiState.value.objectiveSummary.completionPercentage, 0.01f)
    }

    @Test
    fun `exportData exposes share uri`() = runTest(testDispatcher) {
        coEvery { exportDataUseCase() } returns ExportResult(
            uri = "file:///fake/export.json",
            recordCounts = emptyMap()
        )

        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.exportData()
        advanceUntilIdle()

        assertEquals("file:///fake/export.json", viewModel.shareExportUri.value)

        viewModel.consumeShareExportUri()
        assertNull(viewModel.shareExportUri.value)
    }

    @Test
    fun `morning brief is shown when preference says so`() = runTest(testDispatcher) {
        coEvery { shouldShowMorningBriefUseCase() } returns true

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertTrue(viewModel.showMorningBrief.value)

        viewModel.dismissMorningBrief()
        advanceUntilIdle()

        assertFalse(viewModel.showMorningBrief.value)
    }

    @Test
    fun `markInsightAsRead delegates to repository`() = runTest(testDispatcher) {
        val insight = Insight(
            id = 1L,
            title = "Tip",
            description = "Description",
            type = InsightType.PRODUCTIVITY
        )
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.markInsightAsRead(insight)
        advanceUntilIdle()

        io.mockk.coVerify { insightRepository.markAsRead(insight) }
    }

    @Test
    fun `loadDashboard refreshes telemetry summary`() = runTest(testDispatcher) {
        val expectedSummary = TelemetrySummary(
            date = LocalDate.now(),
            commitsToday = 5,
            filesChangedToday = 12,
            insertionsToday = 240,
            deletionsToday = 42,
            buildsSucceededToday = 3,
            buildsFailedToday = 1,
            deploysToday = 2,
            aiPromptsToday = 8
        )
        coEvery { getTelemetrySummaryUseCase.forDate() } returns expectedSummary

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(expectedSummary, viewModel.uiState.value.telemetrySummary)
    }

    @Test
    fun `loadDashboard ignores telemetry summary failure`() = runTest(testDispatcher) {
        coEvery { getTelemetrySummaryUseCase.forDate() } throws RuntimeException("telemetry unavailable")

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.telemetrySummary)
    }

    private fun sampleSession(
        duration: Duration,
        score: Int
    ): Session {
        val startedAt = Instant.now().minus(duration)
        return Session(
            id = 1L,
            vibeType = VibeType.DEEP_WORK,
            startedAt = startedAt,
            endedAt = Instant.now(),
            postSessionMood = Mood.FLOW_STATE,
            productivityScore = ProductivityScore(
                score = score,
                focusWeight = 25f,
                durationWeight = 35f,
                completionWeight = 5f,
                moodBonus = 5f
            )
        )
    }
}
