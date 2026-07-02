package com.vibecoding.android.data.repository

import com.vibecoding.android.data.local.dao.BlockerDao
import com.vibecoding.android.data.local.entity.BlockerEntity
import com.vibecoding.android.data.sync.OfflineSyncScheduler
import com.vibecoding.android.domain.model.Blocker
import com.vibecoding.android.domain.model.BlockerCategory
import com.vibecoding.android.domain.repository.BlockerRepository
import com.vibecoding.android.domain.repository.PendingMutationRepository
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class BlockerRepositoryImplTest {

    private val blockerDao: BlockerDao = mockk(relaxed = true)
    private val pendingMutationRepository: PendingMutationRepository = mockk(relaxed = true)
    private val offlineSyncScheduler: OfflineSyncScheduler = mockk(relaxed = true)

    private lateinit var repository: BlockerRepositoryImpl

    @Before
    fun setup() {
        repository = BlockerRepositoryImpl(
            blockerDao = blockerDao,
            pendingMutationRepository = pendingMutationRepository,
            offlineSyncScheduler = offlineSyncScheduler
        )
        every { offlineSyncScheduler.schedule() } just Runs
    }

    @Test
    fun `createBlocker inserts entity and returns id`() = runTest {
        val blocker = sampleBlocker()
        coEvery { blockerDao.insert(any()) } returns 8L

        val id = repository.createBlocker(blocker)

        assertEquals(8L, id)
        coVerify(exactly = 1) { blockerDao.insert(match { it.sessionId == 1L && it.categoryOrdinal == BlockerCategory.BUILD_ERROR.ordinal }) }
        coVerify(exactly = 1) { pendingMutationRepository.queue(any(), any(), any(), any()) }
        coVerify(exactly = 1) { offlineSyncScheduler.schedule() }
    }

    @Test
    fun `updateBlocker updates entity`() = runTest {
        val blocker = sampleBlocker(id = 3L, description = "Updated")
        coEvery { blockerDao.update(any()) } just Runs

        repository.updateBlocker(blocker)

        coVerify(exactly = 1) { blockerDao.update(match { it.id == 3L && it.description == "Updated" }) }
    }

    @Test
    fun `deleteBlocker deletes entity`() = runTest {
        val blocker = sampleBlocker(id = 4L)
        coEvery { blockerDao.delete(any()) } just Runs

        repository.deleteBlocker(blocker)

        coVerify(exactly = 1) { blockerDao.delete(match { it.id == 4L }) }
    }

    @Test
    fun `getBlockerById returns mapped blocker`() = runTest {
        val entity = sampleBlockerEntity(id = 2L, categoryOrdinal = BlockerCategory.LOGIC_BUG.ordinal)
        coEvery { blockerDao.getById(2L) } returns entity

        val result = repository.getBlockerById(2L)

        assertEquals(BlockerCategory.LOGIC_BUG, result?.category)
        assertEquals("Gradle sync failed", result?.description)
    }

    @Test
    fun `getBlockerById returns null when not found`() = runTest {
        coEvery { blockerDao.getById(99L) } returns null

        val result = repository.getBlockerById(99L)

        assertNull(result)
    }

    @Test
    fun `getAllBlockersStream emits mapped list`() = runTest {
        every { blockerDao.getAllStream() } returns flowOf(
            listOf(
                sampleBlockerEntity(id = 1L, categoryOrdinal = BlockerCategory.BUILD_ERROR.ordinal),
                sampleBlockerEntity(id = 2L, categoryOrdinal = BlockerCategory.AI_MISUNDERSTANDING.ordinal)
            )
        )

        val result = repository.getAllBlockersStream().first()

        assertEquals(2, result.size)
        assertEquals(BlockerCategory.BUILD_ERROR, result[0].category)
        assertEquals(BlockerCategory.AI_MISUNDERSTANDING, result[1].category)
    }

    @Test
    fun `getBlockersBySessionStream filters by session`() = runTest {
        every { blockerDao.getBySessionIdStream(7L) } returns flowOf(
            listOf(sampleBlockerEntity(id = 1L, sessionId = 7L))
        )

        val result = repository.getBlockersBySessionStream(7L).first()

        assertEquals(1, result.size)
        assertEquals(7L, result[0].sessionId)
    }

    @Test
    fun `aggregateBlockersByCategory maps raw aggregates`() = runTest {
        val start = Instant.EPOCH
        val end = Instant.now()
        coEvery { blockerDao.aggregateByCategory(start, end) } returns listOf(
            BlockerDao.BlockerAggregate(BlockerCategory.BUILD_ERROR.ordinal, 2, 45),
            BlockerDao.BlockerAggregate(BlockerCategory.LOGIC_BUG.ordinal, 1, 20)
        )

        val result = repository.aggregateBlockersByCategory(start, end)

        assertEquals(2, result.size)
        assertTrue(result.containsKey(BlockerCategory.BUILD_ERROR))
        assertEquals(45, result[BlockerCategory.BUILD_ERROR]?.totalTimeLostMinutes)
        assertEquals(2, result[BlockerCategory.BUILD_ERROR]?.count)
    }

    private fun sampleBlocker(
        id: Long = 0L,
        description: String = "Gradle sync failed"
    ) = Blocker(
        id = id,
        sessionId = 1L,
        category = BlockerCategory.BUILD_ERROR,
        description = description,
        timeLostMinutes = 15,
        createdAt = Instant.EPOCH
    )

    private fun sampleBlockerEntity(
        id: Long = 0L,
        sessionId: Long = 1L,
        categoryOrdinal: Int = BlockerCategory.BUILD_ERROR.ordinal
    ) = BlockerEntity(
        id = id,
        sessionId = sessionId,
        categoryOrdinal = categoryOrdinal,
        description = "Gradle sync failed",
        timeLostMinutes = 15,
        createdAt = Instant.EPOCH
    )
}
