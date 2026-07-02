package com.vibecoding.android.wear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText

/**
 * Wrist-based session control. A standalone Wear OS companion that lets the
 * user start/stop a focus session from the watch. Session logic lives in the
 * pure [WearSessionController] so it is unit-tested independently of the UI.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WearApp() }
    }
}

@androidx.compose.runtime.Composable
private fun WearApp() {
    val controller = remember { WearSessionController() }
    var state by remember { mutableStateOf(controller.state) }
    MaterialTheme {
        Scaffold(timeText = { TimeText() }) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(text = "Vibe Focus", style = MaterialTheme.typography.title3)
                Text(text = state.label, style = MaterialTheme.typography.body1)
                Button(onClick = { state = controller.toggle() }) {
                    Text(text = controller.primaryActionLabel())
                }
            }
        }
    }
}
