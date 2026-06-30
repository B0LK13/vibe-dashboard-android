package com.vibecoding.android.presentation.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vibecoding.android.domain.model.Mood
import com.vibecoding.android.domain.model.VibeType
import com.vibecoding.android.presentation.components.GlassCard
import com.vibecoding.android.presentation.components.MoodTagBottomSheet
import com.vibecoding.android.presentation.components.VibeSelector
import com.vibecoding.android.presentation.theme.ButtonShape
import com.vibecoding.android.presentation.theme.VibeCodingTheme
import com.vibecoding.android.presentation.theme.color
import com.vibecoding.android.presentation.util.rememberHaptics
import com.vibecoding.android.presentation.viewmodel.TrackerUiState
import com.vibecoding.android.presentation.viewmodel.VibeTrackerViewModel
import java.time.Duration

@Composable
fun TrackerScreen(
    viewModel: VibeTrackerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    TrackerScreenContent(
        uiState = uiState,
        onStart = { vibe, mood -> viewModel.startSession(vibe, mood) },
        onTogglePause = { viewModel.togglePause() },
        onStop = { mood, tasks -> viewModel.stopSession(mood, tasks) },
        onReset = { viewModel.reset() }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TrackerScreenContent(
    uiState: TrackerUiState,
    onStart: (VibeType, Mood?) -> Unit,
    onTogglePause: () -> Unit,
    onStop: (Mood?, Int) -> Unit,
    onReset: () -> Unit
) {
    val haptics = rememberHaptics()
    var selectedVibe by remember { mutableStateOf(VibeType.DEEP_WORK) }
    var showPreSessionSheet by remember { mutableStateOf(false) }
    var showPostSessionSheet by remember { mutableStateOf(false) }
    var completedTasks by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp, bottom = 100.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Vibe Tracker",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Enter flow state. Let the code write itself.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )

        when (uiState) {
            is TrackerUiState.Idle -> {
                VibeSelector(
                    selectedVibe = selectedVibe,
                    onVibeSelected = { selectedVibe = it },
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                GlassCard(glowColor = selectedVibe.color) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = selectedVibe.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = selectedVibe.color
                        )
                        Text(
                            text = selectedVibe.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        haptics.lightClick()
                        showPreSessionSheet = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = ButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = selectedVibe.color,
                        contentColor = Color.Black
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = "Start Session",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            is TrackerUiState.Active -> {
                BreathingTimer(
                    vibeColor = uiState.session.vibeType.color,
                    isPaused = uiState.isPaused,
                    elapsed = uiState.elapsed
                )

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = uiState.session.vibeType.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    color = uiState.session.vibeType.color
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = {
                            haptics.lightClick()
                            onTogglePause()
                        },
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Icon(
                            imageVector = if (uiState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = if (uiState.isPaused) "Resume" else "Pause",
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            haptics.heavyImpact()
                            showPostSessionSheet = true
                        },
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.errorContainer),
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = "Stop",
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            is TrackerUiState.Finished -> {
                GlassCard(glowColor = uiState.session.vibeType.color) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Session Complete",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = formatDuration(uiState.session.duration),
                            style = MaterialTheme.typography.displayLarge,
                            color = uiState.session.vibeType.color,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                        uiState.session.productivityScore?.let { score ->
                            Text(
                                text = "Productivity Score: ${score.score}/100",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onReset,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = ButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(text = "Start New Session", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    if (showPreSessionSheet) {
        MoodTagBottomSheet(
            title = "Pre-Session Check-In",
            subtitle = "How's your energy before you start?",
            onDismiss = { showPreSessionSheet = false },
            onConfirm = { mood ->
                showPreSessionSheet = false
                haptics.lightClick()
                onStart(selectedVibe, mood)
            }
        )
    }

    if (showPostSessionSheet) {
        MoodTagBottomSheet(
            title = "Session Reflection",
            subtitle = "How do you feel now?",
            onDismiss = { showPostSessionSheet = false },
            onConfirm = { mood ->
                showPostSessionSheet = false
                haptics.success()
                onStop(mood, completedTasks)
            }
        )
    }
}

@Composable
private fun BreathingTimer(
    vibeColor: Color,
    isPaused: Boolean,
    elapsed: Duration
) {
    val scale = remember { Animatable(1f) }

    LaunchedEffect(isPaused) {
        if (isPaused) {
            scale.stop()
        } else {
            scale.animateTo(
                targetValue = 1.15f,
                animationSpec = infiniteRepeatable(
                    animation = tween(3000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .size(240.dp)
            .scale(scale.value)
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        vibeColor.copy(alpha = 0.25f),
                        vibeColor.copy(alpha = 0.08f),
                        Color.Transparent
                    )
                )
            )
            .border(
                width = 2.dp,
                color = vibeColor.copy(alpha = 0.5f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formatDuration(elapsed),
                style = MaterialTheme.typography.displayLarge,
                color = Color.White
            )
            if (isPaused) {
                Text(
                    text = "Paused",
                    style = MaterialTheme.typography.labelLarge,
                    color = vibeColor,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

private fun formatDuration(duration: Duration): String {
    val totalSeconds = duration.seconds
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d:%02d", hours, minutes, seconds)
}

@Preview
@Composable
private fun TrackerScreenIdlePreview() {
    VibeCodingTheme {
        TrackerScreenContent(
            uiState = TrackerUiState.Idle,
            onStart = { _, _ -> },
            onTogglePause = {},
            onStop = { _, _ -> },
            onReset = {}
        )
    }
}

@Preview
@Composable
private fun TrackerScreenActivePreview() {
    VibeCodingTheme {
        TrackerScreenContent(
            uiState = TrackerUiState.Active(
                session = com.vibecoding.android.domain.model.Session(
                    vibeType = VibeType.AI_PROMPTING,
                    startedAt = java.time.Instant.now()
                ),
                elapsed = java.time.Duration.ofMinutes(12).plusSeconds(34)
            ),
            onStart = { _, _ -> },
            onTogglePause = {},
            onStop = { _, _ -> },
            onReset = {}
        )
    }
}
