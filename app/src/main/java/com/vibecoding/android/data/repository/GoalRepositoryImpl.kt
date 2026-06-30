package com.vibecoding.android.data.repository

import com.vibecoding.android.data.local.dao.GoalDao
import com.vibecoding.android.data.local.dao.SessionDao
import com.vibecoding.android.data.local.mapper.toDomain
import com.vibecoding.android.data.local.mapper.toEntity
import com.vibecoding.android.data.sync.EntityType
import com.vibecoding.android.data.sync.MutationType
import com.vibecoding.android.data.sync.OfflineSyncScheduler
import com.vibecoding.android.domain.model.Goal
import com.vibecoding.android.domain.model.GoalProgress
import com.vibecoding.android.domain.model.Streak
import com.vibecoding.android.domain.repository.GoalRepository
import com.vibecoding.android.domain.repository.PendingMutationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZoneOffset
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoalRepositoryImpl @Inject constructor(
    private val goalDao: GoalDao,
    private val sessionDao: SessionDao,
    private val pendingMutationRepository: PendingMutationRepository,
    private val offlineSyncScheduler: OfflineSyncScheduler
) : GoalRepository {

    override suspend fun createGoal(goal: Goal): Long {
        val id = goalDao.insert(goal.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.GOAL,
            mutationType = MutationType.CREATE,
            payload = goal.copy(id = id),
            localRecordId = id
        )
        offlineSyncScheduler.schedule()
        return id
    }

    override suspend fun updateGoal(goal: Goal) {
        goalDao.update(goal.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.GOAL,
            mutationType = MutationType.UPDATE,
            payload = goal,
            localRecordId = goal.id
        )
        offlineSyncScheduler.schedule()
    }

    override suspend fun deleteGoal(goal: Goal) {
        goalDao.delete(goal.toEntity())
        pendingMutationRepository.queue(
            entityType = EntityType.GOAL,
            mutationType = MutationType.DELETE,
            payload = goal,
            localRecordId = goal.id
        )
        offlineSyncScheduler.schedule()
    }

    override suspend fun getGoalById(id: Long): Goal? {
        return goalDao.getById(id)?.toDomain()
    }

    override fun getActiveGoalsStream(): Flow<List<Goal>> {
        return goalDao.getActiveGoalsStream().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun calculateProgress(goal: Goal, date: LocalDate): GoalProgress {
        val (periodStart, periodEnd) = when (goal.period) {
            com.vibecoding.android.domain.model.GoalPeriod.DAILY -> date to date
            com.vibecoding.android.domain.model.GoalPeriod.WEEKLY -> {
                val start = date.minusDays(date.dayOfWeek.value.toLong() - 1)
                start to start.plusDays(6)
            }
        }

        val startInstant = periodStart.atStartOfDay(ZoneOffset.UTC).toInstant()
        val endInstant = periodEnd.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant()

        val sessions = sessionDao.getSessionsInRange(startInstant, endInstant)
            .map { it.toDomain() }
            .filter { session ->
                goal.vibeType == null || session.vibeType == goal.vibeType
            }

        val totalSeconds = sessions.sumOf { it.duration.seconds }
        return GoalProgress(
            goal = goal,
            currentDuration = java.time.Duration.ofSeconds(totalSeconds),
            periodStart = periodStart,
            periodEnd = periodEnd,
            sessionsCompleted = sessions.size
        )
    }

    override suspend fun calculateStreak(): Streak {
        val end = LocalDate.now().plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant()
        val start = LocalDate.now().minusYears(10).atStartOfDay(ZoneOffset.UTC).toInstant()
        val sessions = sessionDao.getSessionsInRange(start, end).map { it.toDomain() }

        val datesWithSessions = sessions
            .map { it.startedAt.atOffset(ZoneOffset.UTC).toLocalDate() }
            .toSortedSet()
            .toList()

        var currentStreak = 0
        var longestStreak = 0
        var tempStreak = 0
        var previousDate: LocalDate? = null

        datesWithSessions.forEach { date ->
            if (previousDate != null && date == previousDate!!.plusDays(1)) {
                tempStreak++
            } else {
                tempStreak = 1
            }
            longestStreak = maxOf(longestStreak, tempStreak)
            previousDate = date
        }

        val today = LocalDate.now()
        if (datesWithSessions.lastOrNull() == today || datesWithSessions.lastOrNull() == today.minusDays(1)) {
            currentStreak = tempStreak
        }

        return Streak(
            currentStreakDays = currentStreak,
            longestStreakDays = longestStreak,
            lastSessionDate = datesWithSessions.lastOrNull(),
            totalSessions = sessions.size,
            totalDurationMinutes = sessions.sumOf { it.duration.toMinutes() }
        )
    }
}
