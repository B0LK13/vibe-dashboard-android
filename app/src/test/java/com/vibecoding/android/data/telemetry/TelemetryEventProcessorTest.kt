package com.vibecoding.android.data.telemetry

import com.vibecoding.android.domain.model.TelemetrySource
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TelemetryEventProcessorTest {

    private val processor = TelemetryEventProcessor()
    private var originalUserHome: String? = null

    @Before
    fun setUp() {
        originalUserHome = System.getProperty("user.home")
        System.setProperty("user.home", "/home/user")
    }

    @After
    fun tearDown() {
        originalUserHome?.let { System.setProperty("user.home", it) }
            ?: System.clearProperty("user.home")
    }

    @Test
    fun `parse returns success for valid git commit envelope`() {
        val json = """
            {
                "id": "ev-1",
                "timestamp": "2026-07-02T12:00:00Z",
                "source": "GIT",
                "type": "git.commit.created",
                "repoPath": "/home/user/projects/app",
                "title": "fix: handle null",
                "summary": "1 file changed, 5 insertions(+)",
                "payloadJson": "{\"filesChanged\":1,\"insertions\":5}"
            }
        """.trimIndent()

        val result = processor.parse(json)

        assertTrue(result.isSuccess)
        val event = result.getOrThrow()
        assertEquals("ev-1", event.id)
        assertEquals(TelemetrySource.GIT, event.source)
        assertEquals("git.commit.created", event.type)
        assertTrue(event.repoPath!!.startsWith("~"))
    }

    @Test
    fun `parse returns failure for missing source`() {
        val json = "{\"type\":\"git.commit.created\"}"
        assertTrue(processor.parse(json).isFailure)
    }
}
