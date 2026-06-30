package com.vibecoding.android.domain.repository

import com.vibecoding.android.domain.model.Session
import kotlinx.coroutines.flow.Flow
import java.time.Instant

interface SessionRepository {
    suspend fun createSession(session: Session): Long
    suspend fun updateSession(session: Session)
    suspend fun deleteSession(session: Session)
    suspend fun getSessionById(id: Long): Session?
    fun getAllSessionsStream(): Flow<List<Session>>
    suspend fun getActiveSession(): Session?
    suspend fun getSessionsInRange(start: Instant, end: Instant): List<Session>
    fun getSessionsInRangeStream(start: Instant, end: Instant): Flow<List<Session>>
    suspend fun getSessionCount(): Int
}
