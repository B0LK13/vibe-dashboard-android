package com.vibecoding.android.data.repository

import com.vibecoding.android.data.local.dao.ProjectDao
import com.vibecoding.android.data.local.entity.ProjectEntity
import com.vibecoding.android.data.sync.OfflineSyncScheduler
import com.vibecoding.android.domain.model.Project
import com.vibecoding.android.domain.model.ProjectStatus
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
class ProjectRepositoryImplTest {

    private val projectDao: ProjectDao = mockk(relaxed = true)
    private val pendingMutationRepository: PendingMutationRepository = mockk(relaxed = true)
    private val offlineSyncScheduler: OfflineSyncScheduler = mockk(relaxed = true)

    private lateinit var repository: ProjectRepositoryImpl

    @Before
    fun setup() {
        repository = ProjectRepositoryImpl(
            projectDao = projectDao,
            pendingMutationRepository = pendingMutationRepository,
            offlineSyncScheduler = offlineSyncScheduler
        )
        every { offlineSyncScheduler.schedule() } just Runs
    }

    @Test
    fun `createProject inserts entity and returns id`() = runTest {
        val project = sampleProject()
        coEvery { projectDao.insert(any()) } returns 7L

        val id = repository.createProject(project)

        assertEquals(7L, id)
        coVerify(exactly = 1) { projectDao.insert(match { it.name == "Vibe Dashboard" }) }
        coVerify(exactly = 1) { pendingMutationRepository.queue(any(), any(), any(), any()) }
        coVerify(exactly = 1) { offlineSyncScheduler.schedule() }
    }

    @Test
    fun `updateProject updates entity`() = runTest {
        val project = sampleProject(id = 3L, name = "Updated")
        coEvery { projectDao.update(any()) } just Runs

        repository.updateProject(project)

        coVerify(exactly = 1) { projectDao.update(match { it.id == 3L && it.name == "Updated" }) }
    }

    @Test
    fun `deleteProject deletes entity`() = runTest {
        val project = sampleProject(id = 4L)
        coEvery { projectDao.delete(any()) } just Runs

        repository.deleteProject(project)

        coVerify(exactly = 1) { projectDao.delete(match { it.id == 4L }) }
    }

    @Test
    fun `getProjectById returns mapped project`() = runTest {
        val entity = sampleProjectEntity(id = 2L, name = "Find Me")
        coEvery { projectDao.getById(2L) } returns entity

        val result = repository.getProjectById(2L)

        assertEquals("Find Me", result?.name)
    }

    @Test
    fun `getProjectById returns null when not found`() = runTest {
        coEvery { projectDao.getById(99L) } returns null

        val result = repository.getProjectById(99L)

        assertNull(result)
    }

    @Test
    fun `getAllProjectsStream emits mapped list`() = runTest {
        every { projectDao.getAllStream() } returns flowOf(
            listOf(
                sampleProjectEntity(id = 1L, name = "Alpha"),
                sampleProjectEntity(id = 2L, name = "Beta")
            )
        )

        val result = repository.getAllProjectsStream().first()

        assertEquals(2, result.size)
        assertEquals("Alpha", result[0].name)
        assertEquals("Beta", result[1].name)
    }

    @Test
    fun `getActiveProjectsStream filters active`() = runTest {
        every { projectDao.getActiveStream() } returns flowOf(
            listOf(sampleProjectEntity(id = 1L, statusOrdinal = 0))
        )

        val result = repository.getActiveProjectsStream().first()

        assertEquals(1, result.size)
        assertEquals(ProjectStatus.ACTIVE, result[0].status)
    }

    @Test
    fun `getMostRecentlyActiveProject returns project`() = runTest {
        val entity = sampleProjectEntity(id = 5L, name = "Recent")
        coEvery { projectDao.getMostRecentlyActive() } returns entity

        val result = repository.getMostRecentlyActiveProject()

        assertEquals("Recent", result?.name)
    }

    private fun sampleProject(
        id: Long = 0L,
        name: String = "Vibe Dashboard"
    ) = Project(
        id = id,
        name = name,
        description = "Android MVP",
        packageName = "com.vibecoding.android",
        status = ProjectStatus.ACTIVE,
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH
    )

    private fun sampleProjectEntity(
        id: Long = 0L,
        name: String = "Vibe Dashboard",
        statusOrdinal: Int = 0
    ) = ProjectEntity(
        id = id,
        name = name,
        description = "Android MVP",
        packageName = "com.vibecoding.android",
        statusOrdinal = statusOrdinal,
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH
    )
}
