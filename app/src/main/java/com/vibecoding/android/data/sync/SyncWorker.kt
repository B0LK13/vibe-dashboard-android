package com.vibecoding.android.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.vibecoding.android.data.local.dao.PendingMutationDao
import com.vibecoding.android.data.local.entity.PendingMutationEntity
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Replays pending mutations against the remote source when connectivity returns.
 *
 * Processing order is FIFO. Each mutation is attempted once per run. Successful
 * mutations are marked synced and cleaned up on the next run. Failed mutations
 * are retried up to [MAX_RETRIES]; non-retryable failures are dropped to avoid
 * endless retries.
 */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val remoteSyncDataSource: RemoteSyncDataSource,
    private val pendingMutationDao: PendingMutationDao
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val pending = pendingMutationDao.getPending()
        if (pending.isEmpty()) {
            return Result.success()
        }

        var allSucceeded = true

        pending.forEach { mutation ->
            when (val result = remoteSyncDataSource.sync(mutation)) {
                is SyncResult.Success -> {
                    // Mark synced; the next run will purge synced rows.
                    pendingMutationDao.update(mutation.copy(synced = true))
                }

                is SyncResult.Failure -> {
                    allSucceeded = false
                    if (result.retryable && mutation.retryCount < MAX_RETRIES) {
                        pendingMutationDao.update(
                            mutation.copy(retryCount = mutation.retryCount + 1)
                        )
                    } else {
                        // Drop the mutation: either the failure is permanent or we
                        // have exhausted retries. A real implementation may move this
                        // to a dead-letter queue instead.
                        pendingMutationDao.delete(mutation)
                    }
                }
            }
        }

        // Clean up any rows marked synced by this or earlier runs.
        pendingMutationDao.deleteSynced()

        return if (allSucceeded) Result.success() else Result.retry()
    }

    companion object {
        const val MAX_RETRIES = 5
    }
}
