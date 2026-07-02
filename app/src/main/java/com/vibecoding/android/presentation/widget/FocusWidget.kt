package com.vibecoding.android.presentation.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.vibecoding.android.di.FocusWidgetEntryPoint
import com.vibecoding.android.domain.model.FocusWidgetSnapshot
import dagger.hilt.android.EntryPointAccessors
import java.time.Instant
import java.time.temporal.ChronoUnit

/**
 * Home-screen Glance widget surfacing the current focus streak and today's
 * focused minutes. Reads only local data via Hilt-provided repositories; no
 * network, consistent with the app's offline-first posture.
 */
class FocusWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            FocusWidgetEntryPoint::class.java
        )
        val sessionRepository = entryPoint.sessionRepository()
        val goalRepository = entryPoint.goalRepository()
        val getSnapshot = entryPoint.getFocusWidgetSnapshotUseCase()

        // A 2-day UTC window is enough to cover "today" regardless of the
        // device's local timezone offset from UTC; the pure use case narrows
        // it down to exactly today's sessions.
        val recentSessions = sessionRepository.getSessionsInRange(
            start = Instant.now().minus(2, ChronoUnit.DAYS),
            end = Instant.now()
        )
        val streak = goalRepository.calculateStreak()
        val snapshot = getSnapshot(recentSessions, streak.currentStreakDays)

        provideContent { WidgetContent(snapshot) }
    }

    @Composable
    private fun WidgetContent(snapshot: FocusWidgetSnapshot) {
        GlanceTheme {
            Column(
                modifier = GlanceModifier.fillMaxSize().background(Color(0xFF090D16)).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.Start,
            ) {
                Text("VIBE FOCUS", style = TextStyle(color = ColorProvider(Color(0xFFB967FF)), fontWeight = FontWeight.Bold))
                Text(
                    "${snapshot.todayMinutes} min today",
                    style = TextStyle(color = ColorProvider(Color(0xFFE9E5F0)), fontWeight = FontWeight.Bold),
                )
                Text(
                    "🔥 ${snapshot.currentStreak}-day streak",
                    style = TextStyle(color = ColorProvider(Color(0xFF00E5FF))),
                )
            }
        }
    }
}

class FocusWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FocusWidget()
}
