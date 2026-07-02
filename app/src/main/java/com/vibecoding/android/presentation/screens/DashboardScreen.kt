@file:OptIn(ExperimentalMaterial3Api::class)

package com.vibecoding.android.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vibecoding.android.domain.model.BlockerCategory
import com.vibecoding.android.domain.model.BuildOutcome
import com.vibecoding.android.domain.model.Insight
import com.vibecoding.android.domain.model.InsightType
import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.ProductivityScore
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.TelemetrySummary
import com.vibecoding.android.domain.model.VibeType
import com.vibecoding.android.domain.model.WeeklyTrend
import com.vibecoding.android.presentation.components.ActivityHeatmap
import com.vibecoding.android.data.ai.router.Tier
import com.vibecoding.android.presentation.components.GlassCard
import com.vibecoding.android.presentation.components.InsightCard
import com.vibecoding.android.presentation.components.MorningBriefBottomSheet
import com.vibecoding.android.presentation.components.ProductivitySummaryRow
import com.vibecoding.android.presentation.components.VibeMoodChart
import com.vibecoding.android.presentation.theme.ButtonShape
import com.vibecoding.android.presentation.theme.NeonPurple
import com.vibecoding.android.presentation.theme.VibeCodingTheme
import com.vibecoding.android.presentation.theme.color
import com.vibecoding.android.domain.usecase.BlockerAnalytics
import com.vibecoding.android.domain.usecase.BlockerCause
import com.vibecoding.android.domain.usecase.BuildHealthSummary
import com.vibecoding.android.domain.usecase.HealthTrend
import com.vibecoding.android.domain.usecase.ObjectiveSummary
import com.vibecoding.android.domain.usecase.ProjectHealth
import com.vibecoding.android.presentation.viewmodel.DashboardUiState
import com.vibecoding.android.presentation.viewmodel.DashboardViewModel
import com.vibecoding.android.presentation.viewmodel.HeatmapDay
import com.vibecoding.android.presentation.viewmodel.MorningBriefState
import com.vibecoding.android.presentation.viewmodel.ProductivitySummary
import com.vibecoding.android.presentation.viewmodel.VibeMoodPoint
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val showMorningBrief by viewModel.showMorningBrief.collectAsState()
    val shareExportUri by viewModel.shareExportUri.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(shareExportUri) {
        shareExportUri?.let { uri ->
            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(android.content.Intent.EXTRA_STREAM, android.net.Uri.parse(uri))
                putExtra(android.content.Intent.EXTRA_SUBJECT, "Vibe Dashboard Export")
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = android.content.Intent.createChooser(intent, "Share Vibe Dashboard export")
            context.startActivity(chooser)
            viewModel.consumeShareExportUri()
        }
    }

    DashboardScreenContent(
        uiState = uiState,
        showMorningBrief = showMorningBrief,
        onInsightClick = { viewModel.markInsightAsRead(it) },
        onRegenerateBrief = { viewModel.regenerateMorningBrief() },
        onDismissMorningBrief = { viewModel.dismissMorningBrief() },
        onExportData = { viewModel.exportData() }
    )
}

@Composable
internal fun DashboardScreenContent(
    uiState: DashboardUiState,
    showMorningBrief: Boolean = false,
    onInsightClick: (Insight) -> Unit = {},
    onRegenerateBrief: () -> Unit = {},
    onDismissMorningBrief: () -> Unit = {},
    onExportData: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 100.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Statistics",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Your vibe coding analytics and insights.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )

        MorningBriefSection(
            state = uiState.morningBrief,
            onRegenerate = onRegenerateBrief
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (uiState.isLoading) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 48.dp)
            )
            return
        }

        uiState.errorMessage?.let { message ->
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 48.dp)
            )
            return
        }

        ProductivitySummaryRow(
            totalSessions = uiState.productivitySummary.totalSessions,
            totalDuration = uiState.productivitySummary.totalDuration,
            averageScore = uiState.productivitySummary.averageScore
        )

        Spacer(modifier = Modifier.height(16.dp))

        uiState.telemetrySummary?.let { summary ->
            TelemetrySummarySection(summary = summary)
        }

        Spacer(modifier = Modifier.height(24.dp))

        ActivityHeatmap(
            data = uiState.heatmapData,
            modifier = Modifier.fillMaxWidth(),
            accentColor = NeonPurple
        )

        Spacer(modifier = Modifier.height(24.dp))

        WeeklyTrendsSection(trends = uiState.weeklyTrends)

        Spacer(modifier = Modifier.height(24.dp))

        VibeMoodChart(
            data = uiState.vibeMoodData,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        BlockerAnalyticsSection(analytics = uiState.blockerAnalytics)

        Spacer(modifier = Modifier.height(24.dp))

        ProjectHealthSection(summary = uiState.buildHealthSummary)

        Spacer(modifier = Modifier.height(24.dp))

        BestPerformersSection(summary = uiState.productivitySummary)

        Spacer(modifier = Modifier.height(24.dp))

        ObjectivesSection(summary = uiState.objectiveSummary)

        Spacer(modifier = Modifier.height(24.dp))

        InsightsSection(
            insights = uiState.insights,
            unreadCount = uiState.unreadInsightsCount,
            onInsightClick = onInsightClick
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onExportData,
            modifier = Modifier.fillMaxWidth(),
            shape = ButtonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        ) {
            Text("Export All Data")
        }
    }

    if (showMorningBrief) {
        MorningBriefBottomSheet(
            text = uiState.morningBrief.text,
            tierUsed = uiState.morningBrief.tierUsed,
            onDismiss = onDismissMorningBrief
        )
    }
}

@Composable
private fun MorningBriefSection(
    state: MorningBriefState,
    onRegenerate: () -> Unit
) {
    GlassCard(glowColor = MaterialTheme.colorScheme.primary) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Morning Brief",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TierBadge(tier = state.tierUsed)
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Text(
                    text = state.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            SuggestionChip(
                onClick = onRegenerate,
                label = { Text("Regenerate") },
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

@Composable
private fun TierBadge(tier: Tier) {
    val (label, color) = when (tier) {
        Tier.NANO -> "On-device" to MaterialTheme.colorScheme.primary
        Tier.CLOUD -> "Cloud" to MaterialTheme.colorScheme.tertiary
        Tier.LOCAL -> "Local" to MaterialTheme.colorScheme.secondary
    }
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        modifier = Modifier.padding(start = 8.dp)
    )
}

@Composable
private fun BlockerAnalyticsSection(analytics: BlockerAnalytics) {
    GlassCard(glowColor = MaterialTheme.colorScheme.error) {
        Column {
            Text(
                text = "Blockers & Lost Time",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total Lost",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${analytics.totalTimeLostMinutes} min",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Top Cause",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = analytics.topCategory?.displayName ?: "—",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (analytics.causes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    analytics.causes.take(3).forEach { cause ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${cause.category.displayName} (${cause.count})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${cause.totalTimeLostMinutes} min",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectHealthSection(summary: BuildHealthSummary) {
    val glowColor = when {
        summary.overallScore >= 80 -> MaterialTheme.colorScheme.primary
        summary.overallScore >= 50 -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.error
    }

    GlassCard(glowColor = glowColor) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Project Health",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${summary.overallScore}/100",
                    style = MaterialTheme.typography.titleMedium,
                    color = glowColor
                )
            }

            if (summary.projectHealth.isEmpty()) {
                Text(
                    text = "Log build outcomes on the tracker to see project health.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    summary.projectHealth.take(3).forEach { health ->
                        ProjectHealthRow(health = health)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectHealthRow(health: ProjectHealth) {
    val trendColor = when (health.trend) {
        HealthTrend.IMPROVING -> MaterialTheme.colorScheme.primary
        HealthTrend.STABLE -> MaterialTheme.colorScheme.onSurfaceVariant
        HealthTrend.DECLINING -> MaterialTheme.colorScheme.error
    }
    val outcomeColor = when (health.lastBuildOutcome) {
        BuildOutcome.SUCCESS -> MaterialTheme.colorScheme.primary
        BuildOutcome.FAILURE -> MaterialTheme.colorScheme.error
        BuildOutcome.SKIPPED -> MaterialTheme.colorScheme.onSurfaceVariant
        null -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = health.project.name,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${health.successfulBuilds}/${health.totalBuilds} builds · ${health.trend.name.lowercase().replaceFirstChar { it.uppercase() }}",
                style = MaterialTheme.typography.bodySmall,
                color = trendColor
            )
        }
        Text(
            text = "${health.score}",
            style = MaterialTheme.typography.titleMedium,
            color = outcomeColor
        )
    }
}

@Composable
private fun BestPerformersSection(summary: ProductivitySummary) {
    GlassCard(glowColor = NeonPurple) {
        Column {
            Text(
                text = "Best Performers",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Top Vibe",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = summary.bestVibe?.displayName ?: "—",
                    style = MaterialTheme.typography.bodyLarge,
                    color = summary.bestVibe?.color ?: MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Best Day",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = summary.bestDay ?: "—",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private val weekLabelFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d")

@Composable
private fun WeeklyTrendsSection(trends: List<WeeklyTrend>) {
    GlassCard(glowColor = MaterialTheme.colorScheme.primary) {
        Column {
            Text(
                text = "Weekly Trends",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            val recentTrends = trends.takeLast(4)
            val currentWeek = recentTrends.lastOrNull()

            currentWeek?.let { current ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Week of ${current.weekStart.format(weekLabelFormatter)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (recentTrends.isEmpty()) {
                Text(
                    text = "Complete sessions to see your weekly trend.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val maxDuration = recentTrends.maxOf { it.totalDurationMinutes }.coerceAtLeast(1)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    recentTrends.forEach { trend ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            val barHeightFraction = trend.totalDurationMinutes.toFloat() / maxDuration.toFloat()
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(64.dp)
                                    .background(
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                        shape = MaterialTheme.shapes.small
                                    )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(barHeightFraction.coerceIn(0f, 1f))
                                        .background(
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = MaterialTheme.shapes.small
                                        )
                                        .align(Alignment.BottomCenter)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = trend.weekStart.format(weekLabelFormatter),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                currentWeek?.let { current ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${current.totalSessions} sessions",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatDurationHoursMinutes(current.totalDurationMinutes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Avg ${current.averageScore}/100",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

private fun formatDurationHoursMinutes(totalMinutes: Int): String {
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) {
        "${hours}h ${minutes}m"
    } else {
        "${minutes}m"
    }
}

@Composable
private fun ObjectivesSection(summary: ObjectiveSummary) {
    val glowColor = when {
        summary.completionPercentage >= 0.75f -> MaterialTheme.colorScheme.primary
        summary.completionPercentage >= 0.4f -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.error
    }

    GlassCard(glowColor = glowColor) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Objectives",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${(summary.completionPercentage * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    color = glowColor
                )
            }

            if (summary.total == 0) {
                Text(
                    text = "Create objectives on the Objectives screen to track project milestones.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = buildStatusSummary(summary),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun buildStatusSummary(summary: ObjectiveSummary): String {
    val parts = mutableListOf<String>()
    if (summary.doneCount > 0) parts.add("${summary.doneCount} done")
    if (summary.inProgressCount > 0) parts.add("${summary.inProgressCount} in progress")
    if (summary.blockedCount > 0) parts.add("${summary.blockedCount} blocked")
    if (summary.notStartedCount > 0) parts.add("${summary.notStartedCount} not started")
    return if (parts.isEmpty()) "${summary.total} objectives tracked" else parts.joinToString(", ")
}

@Composable
private fun InsightsSection(
    insights: List<Insight>,
    unreadCount: Int,
    onInsightClick: (Insight) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Insights",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (unreadCount > 0) {
                Text(
                    text = "$unreadCount new",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (insights.isEmpty()) {
            Text(
                text = "Complete more sessions to unlock AI-generated insights.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                insights.forEach { insight ->
                    InsightCard(
                        insight = insight,
                        onClick = { onInsightClick(insight) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetrySummarySection(summary: TelemetrySummary) {
    GlassCard(glowColor = MaterialTheme.colorScheme.primary) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Today from telemetry",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TelemetryStat(label = "Commits", value = summary.commitsToday.toString())
                TelemetryStat(label = "Files", value = summary.filesChangedToday.toString())
                TelemetryStat(label = "+LOC", value = summary.insertionsToday.toString())
                TelemetryStat(label = "-LOC", value = summary.deletionsToday.toString())
            }
        }
    }
}

@Composable
private fun TelemetryStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.headlineSmall)
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}

@Preview
@Composable
private fun DashboardScreenPreview() {
    VibeCodingTheme {
        DashboardScreenContent(
            uiState = DashboardUiState(
                isLoading = false,
                heatmapData = (0..89).map { dayOffset ->
                    val intensity = when {
                        dayOffset % 7 == 0 -> 0.9f
                        dayOffset % 5 == 0 -> 0.5f
                        dayOffset % 3 == 0 -> 0.25f
                        else -> 0f
                    }
                    HeatmapDay(
                        date = LocalDate.now().minusDays(dayOffset.toLong()),
                        totalMinutes = (intensity * 120).toInt(),
                        intensity = intensity
                    )
                }.reversed(),
                vibeMoodData = listOf(
                    VibeMoodPoint(VibeType.DEEP_WORK, Mood.FOCUSED, 5, 75f),
                    VibeMoodPoint(VibeType.AI_PROMPTING, Mood.FLOW_STATE, 4, 60f),
                    VibeMoodPoint(VibeType.DEBUGGING, Mood.FRUSTRATED, 3, 25f),
                    VibeMoodPoint(VibeType.BRAINSTORMING, Mood.HIGH_ENERGY, 2, 40f)
                ),
                productivitySummary = ProductivitySummary(
                    totalSessions = 24,
                    totalDuration = Duration.ofHours(18).plusMinutes(45),
                    averageScore = 78,
                    bestVibe = VibeType.DEEP_WORK,
                    bestDay = "Tuesday"
                ),
                insights = listOf(
                    Insight(
                        title = "Peak Coding Day",
                        description = "You log the most vibe coding time on Tuesday (avg 92 min).",
                        type = InsightType.PRODUCTIVITY
                    ),
                    Insight(
                        title = "Your Power Vibe",
                        description = "Deep Work sessions score highest for you (avg 84/100).",
                        type = InsightType.VIBE,
                        relatedVibe = VibeType.DEEP_WORK
                    )
                ),
                unreadInsightsCount = 2,
                morningBrief = MorningBriefState(
                    isLoading = false,
                    text = "Yesterday you logged 3 sessions for a total of 2h 14m. Your top vibe was Deep Work.",
                    tierUsed = Tier.NANO
                )
            )
        )
    }
}
