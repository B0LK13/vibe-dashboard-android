package com.vibecoding.android.data.sync

import com.vibecoding.android.data.local.entity.PendingMutationEntity

/**
 * Result of attempting to replay one queued mutation against the remote source.
 */
sealed class SyncResult {
    data object Success : SyncResult()

    /**
     * @param retryable true if the failure looks transient (network) and should be retried later.
     */
    data class Failure(val retryable: Boolean) : SyncResult()
}

/**
 * Abstraction over the server/remote data source. Implementations receive a queued
 * [PendingMutationEntity] and must translate it into the appropriate remote API call.
 */
interface RemoteSyncDataSource {
    suspend fun sync(mutation: PendingMutationEntity): SyncResult
}
