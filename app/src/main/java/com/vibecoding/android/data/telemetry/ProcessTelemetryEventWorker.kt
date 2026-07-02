package com.vibecoding.android.data.telemetry

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.vibecoding.android.domain.usecase.LogTelemetryEventUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * WorkManager worker that parses a telemetry JSON envelope and persists the resulting event.
 */
@HiltWorker
class ProcessTelemetryEventWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val processor: TelemetryEventProcessor,
    private val logTelemetryEventUseCase: LogTelemetryEventUseCase
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val json = inputData.getString(KEY_EVENT_JSON)
            ?: return Result.failure()

        return processor.parse(json).fold(
            onSuccess = { event ->
                logTelemetryEventUseCase.invoke(event)
                Result.success()
            },
            onFailure = {
                Result.failure()
            }
        )
    }

    companion object {
        const val KEY_EVENT_JSON = "event_json"
        const val WORK_TAG = "process_telemetry_event"
    }
}
