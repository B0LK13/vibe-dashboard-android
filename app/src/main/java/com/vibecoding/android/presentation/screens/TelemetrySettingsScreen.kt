package com.vibecoding.android.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vibecoding.android.presentation.theme.VibeCodingTheme
import com.vibecoding.android.presentation.viewmodel.TelemetrySettingsViewModel

@Composable
fun TelemetrySettingsScreen(
    viewModel: TelemetrySettingsViewModel = hiltViewModel()
) {
    TelemetrySettingsScreenContent()
}

@Composable
internal fun TelemetrySettingsScreenContent() {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Telemetry",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Live development telemetry is opt-in and local-only. Enable the host agent to feed Git, Gradle, ADB, and AI events.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp)
        )
        // Toggles and configuration placeholders for MVP.
    }
}

@Preview
@Composable
private fun TelemetrySettingsScreenPreview() {
    VibeCodingTheme {
        TelemetrySettingsScreenContent()
    }
}
