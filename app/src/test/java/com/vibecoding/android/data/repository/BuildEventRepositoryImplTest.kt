package com.vibecoding.android.data.repository

import com.vibecoding.android.data.local.dao.BuildEventDao
import com.vibecoding.android.data.local.entity.BuildEventEntity
import com.vibecoding.android.data.sync.OfflineSyncScheduler
import com.vibecoding.android.domain.model.BuildEvent
import com.vibecoding.android.domain.model.BuildOutcome
import com.vibecoding.android.domain.model.BuildType
import com.vibecoding.android.domain.repository.BuildEventRepository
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
class BuildEventRepositoryImplTest {

    private val buildEventDao: BuildEventDao = mockk(relaxed = true)
    private val pendingMutationRepository: PendingMutationRepository = mockk(relaxed = true)
    private val offlineSyncScheduler: OfflineSyncScheduler = mockk(relaxed = true)

    private lateinit var repository: BuildEventRepositoryImpl

    @Before
    fun setup() {
        repository = BuildEventRepositoryImpl(
            buildEventDao = buildEventDao,
            pendingMutationRepository = pendingMutationRepository,
            offlineSyncScheduler = offlineSyncScheduler
        )
        every { offlineSyncScheduler.schedule() } just Runs
    }

    @Test
    fun `createBuildEvent inserts entity and returns id`() = runTest {
        val event = sampleBuildEvent()
        coEvery { buildEventDao.insert(any()) } returns 12L

        val id = repository.createBuildEvent(event)

        assertEquals(12L, id)
        coVerify(exactly = 1) { buildEventDao.insert(match { it.projectId == 1L && it.outcomeOrdinal == BuildOutcome.SUCCESS.ordinal }) }
        coVerify(exactly = 1) { pendingMutationRepository.queue(any(), any(), any(), any()) }
        coVerify(exactly = 1) { offlineSyncScheduler.schedule() }
    }

    @Test
    fun `deleteBuildEvent deletes entity`() = runTest {
        val event = sampleBuildEvent(id = 4L)
        coEvery { buildEventDao.delete(any()) } just Runs

        repository.deleteBuildEvent(event)

        coVerify(exactly = 1) { buildEventDao.delete(match { it.id == 4L }) }
    }

    @Test
    fun `getBuildEventById returns mapped event`() = runTest {
        val entity = sampleBuildEventEntity(id = 2L, outcomeOrdinal = BuildOutcome.FAILURE.ordinal)
        coEvery { buildEventDao.getById(2L) } returns entity

        val result = repository.getBuildEventById(2L)

        assertEquals(BuildOutcome.FAILURE, result?.outcome)
        assertEquals(BuildType.SYNC, result?.type)
    }

    @Test
    fun `getBuildEventById returns null when not found`() = runTest {
        coEvery { buildEventDao.getById(99L) } returns null

        val result = repository.getBuildEventById(99L)

        assertNull(result)
    }

    @Test
    fun `getAllBuildEventsStream emits mapped list`() = runTest {
        every { buildEventDao.getAllStream() } returns flowOf(
            listOf(
                sampleBuildEventEntity(id = 1L, outcomeOrdinal = BuildOutcome.SUCCESS.ordinal),
                sampleBuildEventEntity(id = 2L, outcomeOrdinal = BuildOutcome.FAILURE.ordinal)
            )
        )

        val result = repository.getAllBuildEventsStream().first()

        assertEquals(2, result.size)
        assertEquals(BuildOutcome.SUCCESS, result[0].outcome)
        assertEquals(BuildOutcome.FAILURE, result[1].outcome)
    }

    @Test
    fun `getBuildEventsByProjectStream filters by project`() = runTest {
        every { buildEventDao.getByProjectStream(7L) } returns flowOf(
            listOf(sampleBuildEventEntity(id = 1L, projectId = 7L))
        )

        val result = repository.getBuildEventsByProjectStream(7L).first()

        assertEquals(1, result.size)
        assertEquals(7L, result[0].projectId)
    }

    @Test
    fun `aggregateBuildEventsByProjectAndOutcome maps raw aggregates`() = runTest {
        val start = Instant.EPOCH
        val end = Instant.now()
        coEvery { buildEventDao.aggregateByProjectAndOutcome(start, end) } returns listOf(
            BuildEventDao.BuildEventAggregate(1L, BuildOutcome.SUCCESS.ordinal, 5),
            BuildEventDao.BuildEventAggregate(1L, BuildOutcome.FAILURE.ordinal, 2),
            BuildEventDao.BuildEventAggregate(2L, BuildOutcome.SUCCESS.ordinal, 3)
        )

        val result = repository.aggregateBuildEventsByProjectAndOutcome(start, end)

        assertEquals(2, result.size)
        assertTrue(result[1L]?.containsKey(BuildOutcome.SUCCESS) == true)
        assertEquals(5, result[1L]?.get(BuildOutcome.SUCCESS))
        assertEquals(2, result[1L]?.get(BuildOutcome.FAILURE))
        assertEquals(3, result[2L]?.get(BuildOutcome.SUCCESS))
    }

    private fun sampleBuildEvent(
        id: Long = 0L,
        outcome: BuildOutcome = BuildOutcome.SUCCESS
    ) = BuildEvent(
        id = id,
        projectId = 1L,
        outcome = outcome,
        type = BuildType.SYNC,
        durationMs = 30_000L,
        notes = "Gradle sync",
        createdAt = Instant.EPOCH
    )

    private fun sampleBuildEventEntity(
        id: Long = 0L,
        projectId: Long = 1L,
        outcomeOrdinal: Int = BuildOutcome.SUCCESS.ordinal
    ) = BuildEventEntity(
        id = id,
        projectId = projectId,
        outcomeOrdinal = outcomeOrdinal,
        typeOrdinal = BuildType.SYNC.ordinal,
        durationMs = 30_000L,
        notes = "Gradle sync",
        createdAt = Instant.EPOCH
    )
}
