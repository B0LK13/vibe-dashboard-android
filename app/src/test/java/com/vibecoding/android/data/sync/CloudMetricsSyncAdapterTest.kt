package com.vibecoding.android.data.sync

import com.vibecoding.android.domain.model.ProductivityScore
import com.vibecoding.android.domain.model.Session
import com.vibecoding.android.domain.model.VibeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class CloudMetricsSyncAdapterTest {

    private class RecordingTransport(val status: Int = 200) : CloudTransport {
        var calls = 0
        var lastUrl: String? = null
        var lastBody: String? = null
        override fun post(url: String, jsonBody: String): Int {
            calls++; lastUrl = url; lastBody = jsonBody; return status
        }
    }

    private fun sessions() = listOf(
        Session(
            id = 1,
            vibeType = VibeType.DEEP_WORK,
            startedAt = Instant.parse("2026-07-01T09:00:00Z"),
            endedAt = Instant.parse("2026-07-01T10:00:00Z"),
            notes = "SECRET_NOTE",
            tags = listOf("SECRET_TAG"),
            taskCompletionCount = 3,
            productivityScore = ProductivityScore(
                score = 80, focusWeight = 30f, durationWeight = 40f, completionWeight = 7.5f, moodBonus = 2f
            ),
        ),
    )

    @Test fun disabled_isNoOpAndNeverTouchesNetwork() {
        val t = RecordingTransport()
        val result = CloudMetricsSyncAdapter(t).sync("https://hub.example/sync", sessions(), cloudEnabled = false, online = true)
        assertEquals(CloudMetricsSyncResult.Disabled, result)
        assertEquals(0, t.calls)
    }

    @Test fun offline_isNoOpAndNeverTouchesNetwork() {
        val t = RecordingTransport()
        val result = CloudMetricsSyncAdapter(t).sync("https://hub.example/sync", sessions(), cloudEnabled = true, online = false)
        assertEquals(CloudMetricsSyncResult.Offline, result)
        assertEquals(0, t.calls)
    }

    @Test fun payloadContainsAggregatesButNeverNotesOrTags() {
        val t = RecordingTransport()
        CloudMetricsSyncAdapter(t).sync("https://hub.example/sync", sessions(), cloudEnabled = true, online = true)
        val body = t.lastBody!!
        assertTrue("expected aggregate minutes", body.contains("totalFocusMinutes"))
        assertTrue("expected session count", body.contains("sessionCount"))
        assertFalse("must not leak notes", body.contains("SECRET_NOTE"))
        assertFalse("must not leak tags", body.contains("SECRET_TAG"))
    }

    @Test fun onlineAndEnabled_success() {
        val result = CloudMetricsSyncAdapter(RecordingTransport(status = 200))
            .sync("https://hub.example/sync", sessions(), cloudEnabled = true, online = true)
        assertTrue(result is CloudMetricsSyncResult.Success)
        assertEquals(1, (result as CloudMetricsSyncResult.Success).sessionCount)
    }

    @Test fun serverError_isFailure() {
        val result = CloudMetricsSyncAdapter(RecordingTransport(status = 500))
            .sync("https://hub.example/sync", sessions(), cloudEnabled = true, online = true)
        assertTrue(result is CloudMetricsSyncResult.Failure)
    }

    @Test fun nonHttpsEndpoint_isRejectedWithoutNetwork() {
        val t = RecordingTransport()
        val result = CloudMetricsSyncAdapter(t).sync("http://insecure/sync", sessions(), cloudEnabled = true, online = true)
        assertTrue(result is CloudMetricsSyncResult.Failure)
        assertEquals(0, t.calls)
    }
}
