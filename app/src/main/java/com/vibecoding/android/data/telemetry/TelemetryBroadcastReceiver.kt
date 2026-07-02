package com.vibecoding.android.data.telemetry

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

/**
 * Broadcast receiver that accepts telemetry JSON envelopes and hands them to
 * [ProcessTelemetryEventWorker] for background ingestion.
 */
class TelemetryBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val json = intent.getStringExtra(EXTRA_EVENT_JSON) ?: return

        val inputData = Data.Builder()
            .putString(ProcessTelemetryEventWorker.KEY_EVENT_JSON, json)
            .build()

        val request = OneTimeWorkRequestBuilder<ProcessTelemetryEventWorker>()
            .setInputData(inputData)
            .addTag(ProcessTelemetryEventWorker.WORK_TAG)
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }

    companion object {
        const val EXTRA_EVENT_JSON = "event_json"
    }
}
