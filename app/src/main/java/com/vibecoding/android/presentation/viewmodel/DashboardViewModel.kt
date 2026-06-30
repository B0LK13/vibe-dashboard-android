package com.vibecoding.android.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vibecoding.android.data.ai.router.Tier
import com.vibecoding.android.domain.model.Insight
import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.VibeType
import com.vibecoding.android.domain.repository.InsightRepository
import com.vibecoding.android.domain.repository.SessionRepository
import com.vibecoding.android.domain.usecase.GenerateMorningBriefUseCase
import com.vibecoding.android.domain.usecase.RegenerateInsightsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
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
    val insights: List<Insight> = emptyList(),
    val unreadInsightsCount: Int = 0,
    val morningBrief: MorningBriefState = MorningBriefState(),
    val errorMessage: String? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val insightRepository: InsightRepository,
    private val regenerateInsightsUseCase: RegenerateInsightsUseCase,
    private val generateMorningBriefUseCase: GenerateMorningBriefUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        combine(
            sessionRepository.getAllSessionsStream(),
            insightRepository.getUnreadCountStream()
        ) { sessions, unreadCount ->
            runCatching { refreshDashboard(sessions, unreadCount) }
                .getOrElse { error ->
                    DashboardUiState(
                        isLoading = false,
                        errorMessage = error.message ?: "Could not load statistics"
                    )
                }
        }
            .onEach { state -> _uiState.value = state }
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

    private suspend fun refreshDashboard(
        sessions: List<Session>,
        unreadCount: Int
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
            insights = insights,
            unreadInsightsCount = unreadCount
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
