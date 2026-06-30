package com.vibecoding.android.data.sync

import com.vibecoding.android.data.local.dao.PendingMutationDao
import com.vibecoding.android.data.local.entity.PendingMutationEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class PendingMutationRepositoryImplTest {

    private val fakeDao = FakePendingMutationDao()
    private val repository = PendingMutationRepositoryImpl(fakeDao)

    @Test
    fun `queue inserts a pending mutation with JSON payload`() = runBlocking {
        data class Payload(val id: Long, val name: String)

        val id = repository.queue(
            entityType = EntityType.GOAL,
            mutationType = MutationType.UPDATE,
            payload = Payload(1L, "daily goal"),
            localRecordId = 1L
        )

        assertTrue(id > 0)
        val pending = repository.getPending()
        assertEquals(1, pending.size)
        assertEquals(EntityType.GOAL.name, pending.first().entityType)
        assertEquals(MutationType.UPDATE.name, pending.first().mutationType)
        assertEquals(1L, pending.first().localRecordId)
        assertTrue(pending.first().payloadJson.contains("daily goal"))
    }

    @Test
    fun `markSynced updates synced flag and deleteSynced removes it`() = runBlocking {
        repository.queue(
            entityType = EntityType.SESSION,
            mutationType = MutationType.CREATE,
            payload = "payload",
            localRecordId = 10L
        )

        val mutation = repository.getPending().first()
        repository.markSynced(mutation)

        assertEquals(0, repository.pendingCount())
        repository.deleteSynced()
        assertEquals(0, fakeDao.all.size)
    }

    @Test
    fun `incrementRetry increases retry count`() = runBlocking {
        repository.queue(
            entityType = EntityType.INSIGHT,
            mutationType = MutationType.DELETE,
            payload = "x",
            localRecordId = 5L
        )

        val mutation = repository.getPending().first()
        repository.incrementRetry(mutation)

        assertEquals(1, repository.getPending().first().retryCount)
    }

    private class FakePendingMutationDao : PendingMutationDao {
        val all = mutableListOf<PendingMutationEntity>()
        private val _flow = MutableStateFlow<List<PendingMutationEntity>>(emptyList())

        override suspend fun insert(mutation: PendingMutationEntity): Long {
            val id = if (mutation.id == 0L) all.size + 1L else mutation.id
            val stored = mutation.copy(id = id)
            all.add(stored)
            emit()
            return id
        }

        override suspend fun update(mutation: PendingMutationEntity) {
            val index = all.indexOfFirst { it.id == mutation.id }
            if (index >= 0) {
                all[index] = mutation
                emit()
            }
        }

        override suspend fun delete(mutation: PendingMutationEntity) {
            all.removeAll { it.id == mutation.id }
            emit()
        }

        override suspend fun getPending(): List<PendingMutationEntity> {
            return all.filter { !it.synced }
        }

        override fun getPendingStream(): Flow<List<PendingMutationEntity>> {
            return _flow
        }

        override suspend fun deleteSynced() {
            all.removeAll { it.synced }
            emit()
        }

        override suspend fun pendingCount(): Int {
            return all.count { !it.synced }
        }

        override fun pendingCountStream(): Flow<Int> {
            return _flow.map { list -> list.count { !it.synced } }
        }

        private fun emit() {
            _flow.value = all.toList()
        }
    }
}
