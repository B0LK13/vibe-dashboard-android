package com.vibecoding.android.data.repository

import com.vibecoding.android.data.local.dao.ObjectiveDao
import com.vibecoding.android.data.local.entity.ObjectiveEntity
import com.vibecoding.android.data.sync.OfflineSyncScheduler
import com.vibecoding.android.domain.model.Objective
import com.vibecoding.android.domain.model.ObjectivePriority
import com.vibecoding.android.domain.model.ObjectiveStatus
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
import org.junit.Before
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class ObjectiveRepositoryImplTest {

    private val objectiveDao: ObjectiveDao = mockk(relaxed = true)
    private val pendingMutationRepository: PendingMutationRepository = mockk(relaxed = true)
    private val offlineSyncScheduler: OfflineSyncScheduler = mockk(relaxed = true)

    private lateinit var repository: ObjectiveRepositoryImpl

    @Before
    fun setup() {
        repository = ObjectiveRepositoryImpl(
            objectiveDao = objectiveDao,
            pendingMutationRepository = pendingMutationRepository,
            offlineSyncScheduler = offlineSyncScheduler
        )
        every { offlineSyncScheduler.schedule() } just Runs
    }

    @Test
    fun `createObjective inserts entity and returns id`() = runTest {
        val objective = sampleObjective()
        coEvery { objectiveDao.insert(any()) } returns 9L

        val id = repository.createObjective(objective)

        assertEquals(9L, id)
        coVerify(exactly = 1) { objectiveDao.insert(match { it.title == "Offline sync" }) }
        coVerify(exactly = 1) { pendingMutationRepository.queue(any(), any(), any(), any()) }
        coVerify(exactly = 1) { offlineSyncScheduler.schedule() }
    }

    @Test
    fun `updateObjective updates entity`() = runTest {
        val objective = sampleObjective(id = 3L, title = "Updated")
        coEvery { objectiveDao.update(any()) } just Runs

        repository.updateObjective(objective)

        coVerify(exactly = 1) { objectiveDao.update(match { it.id == 3L && it.title == "Updated" }) }
    }

    @Test
    fun `deleteObjective deletes entity`() = runTest {
        val objective = sampleObjective(id = 4L)
        coEvery { objectiveDao.delete(any()) } just Runs

        repository.deleteObjective(objective)

        coVerify(exactly = 1) { objectiveDao.delete(match { it.id == 4L }) }
    }

    @Test
    fun `getObjectiveById returns mapped objective`() = runTest {
        val entity = sampleObjectiveEntity(id = 2L, title = "Find Me")
        coEvery { objectiveDao.getById(2L) } returns entity

        val result = repository.getObjectiveById(2L)

        assertEquals("Find Me", result?.title)
        assertEquals(ObjectiveStatus.IN_PROGRESS, result?.status)
    }

    @Test
    fun `getObjectiveById returns null when not found`() = runTest {
        coEvery { objectiveDao.getById(99L) } returns null

        val result = repository.getObjectiveById(99L)

        assertNull(result)
    }

    @Test
    fun `getAllObjectivesStream emits mapped list`() = runTest {
        every { objectiveDao.getAllStream() } returns flowOf(
            listOf(
                sampleObjectiveEntity(id = 1L, title = "Alpha"),
                sampleObjectiveEntity(id = 2L, title = "Beta")
            )
        )

        val result = repository.getAllObjectivesStream().first()

        assertEquals(2, result.size)
        assertEquals("Alpha", result[0].title)
        assertEquals("Beta", result[1].title)
    }

    @Test
    fun `getObjectivesByProjectStream emits project objectives`() = runTest {
        every { objectiveDao.getByProjectIdStream(7L) } returns flowOf(
            listOf(sampleObjectiveEntity(id = 1L, projectId = 7L))
        )

        val result = repository.getObjectivesByProjectStream(7L).first()

        assertEquals(1, result.size)
        assertEquals(7L, result[0].projectId)
    }

    @Test
    fun `getObjectivesByStatusStream emits filtered objectives`() = runTest {
        every { objectiveDao.getByStatusStream(ObjectiveStatus.DONE.ordinal) } returns flowOf(
            listOf(sampleObjectiveEntity(id = 1L, statusOrdinal = ObjectiveStatus.DONE.ordinal))
        )

        val result = repository.getObjectivesByStatusStream(ObjectiveStatus.DONE.ordinal).first()

        assertEquals(1, result.size)
        assertEquals(ObjectiveStatus.DONE, result[0].status)
    }

    @Test
    fun `searchObjectives returns mapped results`() = runTest {
        coEvery { objectiveDao.search("network") } returns listOf(
            sampleObjectiveEntity(id = 1L, title = "Network layer")
        )

        val result = repository.searchObjectives("network")

        assertEquals(1, result.size)
        assertEquals("Network layer", result[0].title)
    }

    private fun sampleObjective(
        id: Long = 0L,
        title: String = "Offline sync",
        projectId: Long = 1L
    ) = Objective(
        id = id,
        projectId = projectId,
        title = title,
        description = "Queue mutations and schedule sync.",
        status = ObjectiveStatus.IN_PROGRESS,
        priority = ObjectivePriority.HIGH,
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH
    )

    private fun sampleObjectiveEntity(
        id: Long = 0L,
        title: String = "Offline sync",
        projectId: Long = 1L,
        statusOrdinal: Int = ObjectiveStatus.IN_PROGRESS.ordinal
    ) = ObjectiveEntity(
        id = id,
        projectId = projectId,
        title = title,
        description = "Queue mutations and schedule sync.",
        statusOrdinal = statusOrdinal,
        priorityOrdinal = ObjectivePriority.HIGH.ordinal,
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH
    )
}
