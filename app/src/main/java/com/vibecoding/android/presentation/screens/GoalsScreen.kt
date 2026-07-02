package com.vibecoding.android.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vibecoding.android.domain.model.GoalPeriod
import com.vibecoding.android.domain.model.GoalProgress
import com.vibecoding.android.domain.model.Streak
import com.vibecoding.android.domain.model.VibeType
import com.vibecoding.android.presentation.components.AchievementCard
import com.vibecoding.android.presentation.components.AddGoalDialog
import com.vibecoding.android.presentation.components.FlameBadge
import com.vibecoding.android.presentation.components.GlassCard
import com.vibecoding.android.presentation.components.GoalProgressCard
import com.vibecoding.android.presentation.components.StreakCard
import com.vibecoding.android.presentation.theme.ButtonShape
import com.vibecoding.android.presentation.theme.MintGreen
import com.vibecoding.android.presentation.theme.SolarYellow
import com.vibecoding.android.presentation.theme.VibeCodingTheme
import com.vibecoding.android.presentation.util.rememberHaptics
import com.vibecoding.android.presentation.viewmodel.Achievement
import com.vibecoding.android.presentation.viewmodel.GoalsUiState
import com.vibecoding.android.presentation.viewmodel.GoalsViewModel
import java.time.Duration
import java.time.LocalDate

@Composable
fun GoalsScreen(
    viewModel: GoalsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    GoalsScreenContent(
        uiState = uiState,
        onCreateGoal = { period, minutes, vibe ->
            viewModel.createGoal(period, minutes, vibe)
        },
        onDeleteGoal = { progress ->
            viewModel.deleteGoal(progress.goal)
        }
    )
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun GoalsScreenContent(
    uiState: GoalsUiState,
    onCreateGoal: (GoalPeriod, Long, VibeType?) -> Unit = { _, _, _ -> },
    onDeleteGoal: (GoalProgress) -> Unit = {}
) {
    val haptics = rememberHaptics()
    var showAddGoal by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(top = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                HeaderSection()
            }

            item {
                StreakCard(
                    streak = uiState.streak,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                FlameBadge(streakDays = uiState.streak.currentStreakDays)
            }

            item {
                Text(
                    text = "Goals",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (uiState.isLoading) {
                item {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 32.dp)
                    )
                }
            } else if (uiState.goals.isEmpty()) {
                item {
                    EmptyGoalsPlaceholder()
                }
            } else {
                items(
                    items = uiState.goals,
                    key = { it.goal.id },
                    contentType = { "goal" }
                ) { progress ->
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(animationSpec = tween(300)) + scaleIn(
                            initialScale = 0.9f,
                            animationSpec = tween(300)
                        ),
                        exit = fadeOut(animationSpec = tween(200)),
                        modifier = Modifier.animateItem()
                    ) {
                        GoalProgressCard(
                            progress = progress,
                            onDelete = { onDeleteGoal(progress) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Achievements",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            items(
                items = uiState.achievements,
                key = { it.id },
                contentType = { "achievement" }
            ) { achievement ->
                AchievementCard(
                    achievement = achievement,
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()
                )
            }

            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }

        FloatingActionButton(
        onClick = {
            haptics.lightClick()
            showAddGoal = true
        },
        shape = ButtonShape,
        containerColor = MintGreen,
        contentColor = androidx.compose.ui.graphics.Color.Black,
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(20.dp)
    ) {
        Icon(imageVector = Icons.Default.Add, contentDescription = "Add goal")
    }

    if (showAddGoal) {
        AddGoalDialog(
            onDismiss = { showAddGoal = false },
            onConfirm = { period, minutes, vibe ->
                haptics.success()
                onCreateGoal(period, minutes, vibe)
                showAddGoal = false
            }
        )
    }
}
}

@Composable
private fun HeaderSection() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Goals & Streaks",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Build momentum. Crush targets. Unlock achievements.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
        )
    }
}

@Composable
private fun EmptyGoalsPlaceholder() {
    GlassCard(glowColor = SolarYellow) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "No goals yet",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Tap the + button to set your first daily or weekly flow target.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Preview
@Composable
private fun GoalsScreenPreview() {
    VibeCodingTheme {
        GoalsScreenContent(
            uiState = GoalsUiState(
                isLoading = false,
                goals = listOf(
                    GoalProgress(
                        goal = com.vibecoding.android.domain.model.Goal(
                            period = GoalPeriod.DAILY,
                            targetDuration = Duration.ofMinutes(90),
                            vibeType = VibeType.DEEP_WORK
                        ),
                        currentDuration = Duration.ofMinutes(63),
                        periodStart = LocalDate.now(),
                        periodEnd = LocalDate.now(),
                        sessionsCompleted = 2
                    ),
                    GoalProgress(
                        goal = com.vibecoding.android.domain.model.Goal(
                            period = GoalPeriod.WEEKLY,
                            targetDuration = Duration.ofHours(8)
                        ),
                        currentDuration = Duration.ofHours(5).plusMinutes(30),
                        periodStart = LocalDate.now(),
                        periodEnd = LocalDate.now(),
                        sessionsCompleted = 8
                    )
                ),
                streak = Streak(
                    currentStreakDays = 5,
                    longestStreakDays = 12,
                    lastSessionDate = LocalDate.now(),
                    totalSessions = 42,
                    totalDurationMinutes = 2580
                ),
                achievements = listOf(
                    Achievement(
                        id = "first_session",
                        title = "First Vibe",
                        description = "Complete your first vibe coding session.",
                        isUnlocked = true
                    ),
                    Achievement(
                        id = "three_day_streak",
                        title = "On Fire",
                        description = "Maintain a 3-day streak.",
                        isUnlocked = true
                    ),
                    Achievement(
                        id = "centurion",
                        title = "Centurion",
                        description = "Log 100 hours of vibe coding.",
                        isUnlocked = false
                    )
                )
            )
        )
    }
}
