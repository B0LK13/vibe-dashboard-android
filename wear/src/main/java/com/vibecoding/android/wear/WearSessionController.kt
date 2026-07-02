package com.vibecoding.android.wear

/**
 * Pure, Android-free state machine for wrist-based focus-session control. Kept
 * free of Android/IO so the control logic is unit-testable; the Wear Compose UI
 * renders [state] and calls [toggle].
 */
data class WearSessionState(val isRunning: Boolean, val label: String)

class WearSessionController(startRunning: Boolean = false) {
    var state: WearSessionState = stateFor(startRunning)
        private set

    fun toggle(): WearSessionState {
        state = stateFor(!state.isRunning)
        return state
    }

    fun primaryActionLabel(): String = if (state.isRunning) "Stop focus" else "Start focus"

    private fun stateFor(running: Boolean): WearSessionState =
        WearSessionState(isRunning = running, label = if (running) "Focusing" else "Idle")
}
