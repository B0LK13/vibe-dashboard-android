package com.vibecoding.android.data.sync

import com.vibecoding.android.data.local.entity.PendingMutationEntity
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Placeholder remote sync implementation that always reports success.
 *
 * Replace this with a real network client (e.g., Retrofit/Ktor) once the backend
 * API is available. Keeping it as a stub lets the offline queue, worker, and UI
 * wiring be tested end-to-end without a live server.
 */
@Singleton
class StubRemoteSyncDataSource @Inject constructor() : RemoteSyncDataSource {

    override suspend fun sync(mutation: PendingMutationEntity): SyncResult {
        // TODO: map mutation.entityType + mutation.mutationType to the proper API call.
        return SyncResult.Success
    }
}
