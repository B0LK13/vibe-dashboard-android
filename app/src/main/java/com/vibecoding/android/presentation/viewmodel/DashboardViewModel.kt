package com.vibecoding.android.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vibecoding.android.data.ai.router.Tier
import com.vibecoding.android.domain.model.Insight
import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.Project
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
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import javax.inject.Inject

data class HeatmapDay(
    val date: LocalDate,
    val totalMinutes: Int,
    val intensity: Float // 0f..1f
)

data class VibeMoodPoint(
    val vibe: VibeType,
    val mood: Mood,
    val sessionCount: Int,
    val averageMinutes: Float
)

data class ProductivitySummary(
    val totalSessions: Int,
    val totalDuration: Duration,
    val averageScore: Int,
    val bestVibe: VibeType?,
    val bestDay: String?
)

data class MorningBriefState(
    val isLoading: Boolean = true,
    val text: String = "",
    val tierUsed: Tier = Tier.LOCAL
)

data class DashboardUiState(
    val isLoading: Boolean = true,
    val heatmapData: List<HeatmapDay> = emptyList(),
    val vibeMoodData: List<VibeMoodPoint> = emptyList(),
    val productivitySummary: ProductivitySummary = ProductivitySummary(
        totalSessions = 0,
        totalDuration = Duration.ZERO,
        averageScore = 0,
        bestVibe = null,
        bestDay = null
    ),
    val weeklyTrends: List<WeeklyTrend> = emptyList(),
    val insights: List<Insight> = emptyList(),
    val unreadInsightsCount: Int = 0,
    val morningBrief: MorningBriefState = MorningBriefState(),
    val blockerAnalytics: BlockerAnalytics = BlockerAnalytics(
        totalBlockers = 0,
        totalTimeLostMinutes = 0,
        topCategory = null,
        topCategoryTimeLostMinutes = 0,
        causes = emptyList()
    ),
    val buildHealthSummary: BuildHealthSummary = BuildHealthSummary(
        overallScore = 100,
        projectHealth = emptyList(),
        totalBuilds = 0,
        failedBuilds = 0
    ),
    val objectiveSummary: ObjectiveSummary = ObjectiveSummary(
        total = 0,
        byStatus = emptyMap(),
        completionPercentage = 0f
    ),
    val telemetrySummary: TelemetrySummary? = null,
    val errorMessage: String? = null
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val projectRepository: ProjectRepository,
    private val insightRepository: InsightRepository,
    private val regenerateInsightsUseCase: RegenerateInsightsUseCase,
    private val generateMorningBriefUseCase: GenerateMorningBriefUseCase,
    private val blockerAnalyticsUseCase: BlockerAnalyticsUseCase,
    private val projectHealthUseCase: ProjectHealthUseCase,
    private val shouldShowMorningBriefUseCase: ShouldShowMorningBriefUseCase,
    private val markMorningBriefShownUseCase: MarkMorningBriefShownUseCase,
    private val exportDataUseCase: ExportDataUseCase,
    private val getProjectObjectiveSummaryUseCase: GetProjectObjectiveSummaryUseCase,
    private val getWeeklyTrendsUseCase: GetWeeklyTrendsUseCase,
    private val getTelemetrySummaryUseCase: GetTelemetrySummaryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val _showMorningBrief = MutableStateFlow(false)
    val showMorningBrief: StateFlow<Boolean> = _showMorningBrief.asStateFlow()

    private val _shareExportUri = MutableStateFlow<String?>(null)
    val shareExportUri: StateFlow<String?> = _shareExportUri.asStateFlow()

    init {
        val buildHealthFlow = projectRepository.getActiveProjectsStream()
            .flatMapLatest { projects -> projectHealthUseCase(projects) }

        combine(
            sessionRepository.getAllSessionsStream(),
            projectRepository.getActiveProjectsStream(),
            insightRepository.getUnreadCountStream(),
            blockerAnalyticsUseCase(),
            buildHealthFlow,
            getProjectObjectiveSummaryUseCase()
        ) { values ->
            val sessions = values[0] as List<Session>
            val projects = values[1] as List<Project>
            val unreadCount = values[2] as Int
            val blockerAnalytics = values[3] as BlockerAnalytics
            val buildHealth = values[4] as BuildHealthSummary
            val objectiveSummary = values[5] as ObjectiveSummary
            val weeklyTrends = getWeeklyTrendsUseCase(sessions)
            runCatching {
                buildDashboardState(
                    sessions,
                    projects,
                    unreadCount,
                    blockerAnalytics,
                    buildHealth,
                    objectiveSummary,
                    weeklyTrends
                )
            }
                .getOrElse { error ->
                    DashboardUiState(
                        isLoading = false,
                        errorMessage = error.message ?: "Could not load statistics"
                    )
                }
        }
            .onEach { state ->
                _uiState.value = state
                refreshDashboard()
            }
            .launchIn(viewModelScope)

        viewModelScope.launch {
            runCatching { regenerateInsightsIfEmpty() }
        }

        viewModelScope.launch {
            runCatching { generateMorningBrief() }
        }
    }

    fun regenerateMorningBrief(tier: Tier? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                morningBrief = _uiState.value.morningBrief.copy(isLoading = true)
            )
            runCatching { generateMorningBrief(preferredTier = tier) }
        }
    }

    private suspend fun generateMorningBrief(preferredTier: Tier? = null) {
        val brief = generateMorningBriefUseCase(preferredTier)
        _uiState.value = _uiState.value.copy(
            morningBrief = MorningBriefState(
                isLoading = false,
                text = brief.text,
                tierUsed = brief.tierUsed
            )
        )
        if (shouldShowMorningBriefUseCase()) {
            _showMorningBrief.value = true
        }
    }

    fun dismissMorningBrief() {
        viewModelScope.launch {
            runCatching { markMorningBriefShownUseCase() }
            _showMorningBrief.value = false
        }
    }

    fun exportData() {
        viewModelScope.launch {
            runCatching {
                _shareExportUri.value = exportDataUseCase().uri
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    errorMessage = error.message ?: "Could not export data"
                )
            }
        }
    }

    fun consumeShareExportUri() {
        _shareExportUri.value = null
    }

    fun markInsightAsRead(insight: Insight) {
        viewModelScope.launch {
            insightRepository.markAsRead(insight)
        }
    }

    fun regenerateInsights() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            runCatching { regenerateInsightsUseCase.regenerate(lookbackDays = 90) }
            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }

    private suspend fun regenerateInsightsIfEmpty() {
        val current = insightRepository.getAllInsightsStream().first()
        if (current.isEmpty()) {
            regenerateInsightsUseCase.regenerate(lookbackDays = 90)
        }
    }

    fun refreshDashboard() {
        viewModelScope.launch {
            val telemetrySummary = try {
                getTelemetrySummaryUseCase.forDate()
            } catch (_: Exception) {
                null
            }
            _uiState.update { it.copy(telemetrySummary = telemetrySummary) }
        }
    }

    private suspend fun buildDashboardState(
        sessions: List<Session>,
        projects: List<Project>,
        unreadCount: Int,
        blockerAnalytics: BlockerAnalytics,
        buildHealthSummary: BuildHealthSummary,
        objectiveSummary: ObjectiveSummary,
        weeklyTrends: List<WeeklyTrend> = emptyList()
    ): DashboardUiState {
        val endedSessions = sessions.filter { it.endedAt != null }
        val heatmap = computeHeatmap(endedSessions)
        val vibeMood = computeVibeMoodData(endedSessions)
        val summary = computeProductivitySummary(endedSessions)
        val insights = insightRepository.getUnreadInsightsStream(5).first()

        return _uiState.value.copy(
            isLoading = false,
            heatmapData = heatmap,
            vibeMoodData = vibeMood,
            productivitySummary = summary,
            weeklyTrends = weeklyTrends,
            insights = insights,
            unreadInsightsCount = unreadCount,
            blockerAnalytics = blockerAnalytics,
            buildHealthSummary = buildHealthSummary,
            objectiveSummary = objectiveSummary
        )
    }

    private fun computeHeatmap(sessions: List<Session>): List<HeatmapDay> {
        if (sessions.isEmpty()) return emptyList()

        val today = LocalDate.now()
        val start = today.minusDays(90)

        val minutesByDay = sessions
            .groupBy { it.startedAt.atZone(ZoneId.systemDefault()).toLocalDate() }
            .mapValues { entry ->
                entry.value.sumOf { it.duration.toMinutes().coerceAtLeast(0) }.toInt()
            }

        val maxMinutes = minutesByDay.values.maxOrNull()?.coerceAtLeast(1) ?: 1

        return generateSequence(start) { it.plusDays(1) }
            .takeWhile { !it.isAfter(today) }
            .map { date ->
                val minutes = minutesByDay[date] ?: 0
                HeatmapDay(
                    date = date,
                    totalMinutes = minutes,
                    intensity = (minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0f, 1f)
                )
            }
            .toList()
    }

    private fun computeVibeMoodData(sessions: List<Session>): List<VibeMoodPoint> {
        val withMood = sessions.mapNotNull { session ->
            session.postSessionMood?.let { mood ->
                Triple(session.vibeType, mood, session.duration.toMinutes())
            }
        }
        if (withMood.isEmpty()) return emptyList()

        return withMood
            .groupBy { it.first to it.second }
            .map { (pair, list) ->
                val minutes = list.map { it.third.coerceAtLeast(0) }.average().toFloat()
                VibeMoodPoint(
                    vibe = pair.first,
                    mood = pair.second,
                    sessionCount = list.size,
                    averageMinutes = if (minutes.isFinite()) minutes else 0f
                )
            }
    }

    private fun computeProductivitySummary(sessions: List<Session>): ProductivitySummary {
        if (sessions.isEmpty()) {
            return ProductivitySummary(
                totalSessions = 0,
                totalDuration = Duration.ZERO,
                averageScore = 0,
                bestVibe = null,
                bestDay = null
            )
        }

        val totalDuration = sessions.fold(Duration.ZERO) { acc, session ->
            val duration = session.duration
            acc.plus(if (duration.isNegative) Duration.ZERO else duration)
        }

        val scores = sessions.mapNotNull { it.productivityScore?.score }
        val averageScore = if (scores.isNotEmpty()) {
            scores.average().toInt().coerceIn(0, 100)
        } else 0

        val bestVibe = sessions
            .groupBy { it.vibeType }
            .maxByOrNull { entry ->
                entry.value.mapNotNull { it.productivityScore?.score }.average()
            }
            ?.key

        val bestDay = sessions
            .groupBy { it.startedAt.atZone(ZoneId.systemDefault()).dayOfWeek }
            .maxByOrNull { entry ->
                entry.value.sumOf { it.duration.toMinutes() }
            }
            ?.key
            ?.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.getDefault())

        return ProductivitySummary(
            totalSessions = sessions.size,
            totalDuration = totalDuration,
            averageScore = averageScore,
            bestVibe = bestVibe,
            bestDay = bestDay
        )
    }
}
