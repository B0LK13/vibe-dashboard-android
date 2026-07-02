package com.vibecoding.android.wear

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WearSessionControllerTest {

    @Test fun startsIdle() {
        val controller = WearSessionController()
        assertFalse(controller.state.isRunning)
        assertEquals("Idle", controller.state.label)
    }

    @Test fun toggleStartsAndStopsSession() {
        val controller = WearSessionController()
        val running = controller.toggle()
        assertTrue(running.isRunning)
        assertEquals("Focusing", running.label)

        val stopped = controller.toggle()
        assertFalse(stopped.isRunning)
        assertEquals("Idle", stopped.label)
    }

    @Test fun primaryActionLabelReflectsState() {
        val controller = WearSessionController()
        assertEquals("Start focus", controller.primaryActionLabel())
        controller.toggle()
        assertEquals("Stop focus", controller.primaryActionLabel())
    }
}
