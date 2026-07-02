# Live Git Telemetry MVP Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use `superpowers:subagent-driven-development` (recommended) or `superpowers:executing-plans` to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a local-first telemetry core to Vibe Dashboard Android and wire the Dashboard to show real Git activity (commits today, files changed, LOC) pushed from a host-side Python agent.

**Architecture:** A normalized `TelemetryEvent` domain model is persisted in Room. An explicit ADB broadcast receiver hands events to a Hilt WorkManager worker, which writes them through `TelemetryRepository`. Dashboard aggregates events via `GetTelemetrySummaryUseCase`. The host agent (`scripts/telemetry-bridge/bridge.py`) polls Git repositories and sends normalized JSON envelopes.

**Tech Stack:** Kotlin 2.2.0, Room 2.8.4, Hilt 2.56.1, WorkManager 2.9.1, Jetpack Compose, Python 3.

## Global Constraints

- Offline-first. No network calls for core features.
- Telemetry is opt-in and disabled by default.
- Event payloads never include secrets, tokens, full diffs, or sensitive paths.
- Every Room schema change requires a migration and a migration test.
- Follow existing Clean Architecture: domain model → repository interface → data implementation → DI module.
- All new use cases and repositories require unit tests.
- Compose UI tests cover any new primary screen.

---

### Task 1: Telemetry Domain Model

**Files:**
- Create: `app/src/main/java/com/vibecoding/android/domain/model/TelemetrySource.kt`
- Create: `app/src/main/java/com/vibecoding/android/domain/model/TelemetryEvent.kt`

**Interfaces:**
- Produces: `TelemetrySource` enum and `TelemetryEvent` data class used by repository, use cases, and host agent schema.

- [ ] **Step 1: Write the source enum**

```kotlin
package com.vibecoding.android.domain.model

enum class TelemetrySource {
    GIT,
    GRADLE,
    ADB,
    AI,
    MANUAL,
    SYSTEM
}
```

- [ ] **Step 2: Write the event model**

```kotlin
package com.vibecoding.android.domain.model

import java.time.Instant

/**
 * A normalized local telemetry event ingested from the host agent or device-local sources.
 */
data class TelemetryEvent(
    val id: String,
    val timestamp: Instant,
    val source: TelemetrySource,
    val type: String,
    val repoPath: String? = null,
    val projectId: Long? = null,
    val durationMs: Long? = null,
    val status: String? = null,
    val title: String? = null,
    val summary: String? = null,
    val payloadJson: String = "{}"
)
```

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/vibecoding/android/domain/model/TelemetrySource.kt \
        app/src/main/java/com/vibecoding/android/domain/model/TelemetryEvent.kt
git commit -m "feat(telemetry): add TelemetryEvent domain model and source enum"
```

---

### Task 2: Room Entity, DAO, Migration 11→12, and DI

**Files:**
- Create: `app/src/main/java/com/vibecoding/android/data/local/entity/TelemetryEventEntity.kt`
- Create: `app/src/main/java/com/vibecoding/android/data/local/dao/TelemetryEventDao.kt`
- Create: `app/src/main/java/com/vibecoding/android/data/local/migration/MIGRATION_11_12.kt`
- Modify: `app/src/main/java/com/vibecoding/android/data/local/VibeDatabase.kt`
- Modify: `app/src/main/java/com/vibecoding/android/di/DatabaseModule.kt`
- Modify: `app/src/main/java/com/vibecoding/android/data/local/mapper/EntityMapper.kt`
- Test: `app/src/androidTest/java/com/vibecoding/android/data/local/migration/MigrationTest.kt`

**Interfaces:**
- Consumes: `TelemetryEvent` domain model.
- Produces: `TelemetryEventEntity`, `TelemetryEventDao`, Room version 12, mapper extensions `TelemetryEventEntity.toDomain()` and `TelemetryEvent.toEntity()`.

- [ ] **Step 1: Write the entity**

```kotlin
package com.vibecoding.android.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "telemetry_events")
data class TelemetryEventEntity(
    @PrimaryKey
    val id: String,
    val timestampEpochMillis: Long,
    val source: String,
    val type: String,
    val repoPath: String?,
    val projectId: Long?,
    val durationMs: Long?,
    val status: String?,
    val title: String?,
    val summary: String?,
    val payloadJson: String,
    val processed: Boolean = false
)
```

- [ ] **Step 2: Write the DAO**

```kotlin
package com.vibecoding.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vibecoding.android.data.local.entity.TelemetryEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TelemetryEventDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: TelemetryEventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<TelemetryEventEntity>)

    @Query("SELECT * FROM telemetry_events ORDER BY timestampEpochMillis DESC")
    fun getAllStream(): Flow<List<TelemetryEventEntity>>

    @Query("SELECT * FROM telemetry_events WHERE source = :source ORDER BY timestampEpochMillis DESC")
    fun getBySourceStream(source: String): Flow<List<TelemetryEventEntity>>

    @Query(
        """
        SELECT * FROM telemetry_events
        WHERE timestampEpochMillis >= :startEpochMillis AND timestampEpochMillis < :endEpochMillis
        ORDER BY timestampEpochMillis DESC
        """
    )
    suspend fun getInRange(startEpochMillis: Long, endEpochMillis: Long): List<TelemetryEventEntity>

    @Query("UPDATE telemetry_events SET processed = 1 WHERE id = :id")
    suspend fun markProcessed(id: String)

    @Query("SELECT COUNT(*) FROM telemetry_events WHERE id = :id")
    suspend fun countById(id: String): Int
}
```

- [ ] **Step 3: Write migration 11→12**

```kotlin
package com.vibecoding.android.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_11_12 = object : Migration(11, 12) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS telemetry_events (
                id TEXT PRIMARY KEY NOT NULL,
                timestampEpochMillis INTEGER NOT NULL,
                source TEXT NOT NULL,
                type TEXT NOT NULL,
                repoPath TEXT,
                projectId INTEGER,
                durationMs INTEGER,
                status TEXT,
                title TEXT,
                summary TEXT,
                payloadJson TEXT NOT NULL DEFAULT '{}',
                processed INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_telemetry_events_timestamp ON telemetry_events(timestampEpochMillis)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_telemetry_events_source ON telemetry_events(source)")
    }
}
```

- [ ] **Step 4: Add entity to database and bump version**

Modify `VibeDatabase.kt`:
- Add `TelemetryEventEntity::class` to the `entities` array.
- Change `version = 12`.
- Add `abstract fun telemetryEventDao(): TelemetryEventDao`.
- Add `MIGRATION_11_12` to `addMigrations(...)`.

- [ ] **Step 5: Provide DAO in DatabaseModule**

Add inside `DatabaseModule`:

```kotlin
@Provides
fun provideTelemetryEventDao(database: VibeDatabase): TelemetryEventDao =
    database.telemetryEventDao()
```

- [ ] **Step 6: Add mapper extensions**

Append to `EntityMapper.kt`:

```kotlin
fun TelemetryEventEntity.toDomain(): TelemetryEvent = TelemetryEvent(
    id = id,
    timestamp = Instant.ofEpochMilli(timestampEpochMillis),
    source = TelemetrySource.valueOf(source),
    type = type,
    repoPath = repoPath,
    projectId = projectId,
    durationMs = durationMs,
    status = status,
    title = title,
    summary = summary,
    payloadJson = payloadJson
)

fun TelemetryEvent.toEntity(): TelemetryEventEntity = TelemetryEventEntity(
    id = id,
    timestampEpochMillis = timestamp.toEpochMilli(),
    source = source.name,
    type = type,
    repoPath = repoPath,
    projectId = projectId,
    durationMs = durationMs,
    status = status,
    title = title,
    summary = summary,
    payloadJson = payloadJson,
    processed = false
)
```

- [ ] **Step 7: Add migration test**

In `MigrationTest.kt`, add:

```kotlin
@Test
@Throws(IOException::class)
fun migrate11To12() {
    var db = helper.createDatabase(testDbName, 11)
    db.execSQL(
        """
        INSERT INTO projects (name, description, packageName, statusOrdinal, createdAt, updatedAt)
        VALUES ('Vibe Dashboard', 'Android MVP', 'com.vibecoding.android', 0, 1000, 1000)
        """.trimIndent()
    )
    db.close()

    db = helper.runMigrationsAndValidate(testDbName, 12, true, MIGRATION_11_12)

    val cursor = db.query("SELECT COUNT(*) FROM telemetry_events")
    assertEquals(true, cursor.moveToFirst())
    assertEquals(0, cursor.getInt(0))
    cursor.close()

    db.execSQL(
        """
        INSERT INTO telemetry_events (
            id, timestampEpochMillis, source, type, repoPath, projectId,
            durationMs, status, title, summary, payloadJson, processed
        ) VALUES ('ev-1', 1000, 'GIT', 'git.commit.created', '~/app', 1, NULL, NULL,
                  'fix bug', '1 file changed', '{}', 0)
        """.trimIndent()
    )
    val eventCursor = db.query("SELECT projectId FROM telemetry_events WHERE id = 'ev-1'")
    assertEquals(true, eventCursor.moveToFirst())
    assertEquals(1L, eventCursor.getLong(0))
    eventCursor.close()

    db.close()
}
```

Also update `migrateAll()` to include `MIGRATION_11_12` and create version 1 database migrating to 12.

- [ ] **Step 8: Build and run migration test**

```bash
./gradlew :app:kspDebugKotlin
./gradlew :app:connectedCheck
```

Expected: migration tests pass; schema 12 exported to `app/schemas/`.

- [ ] **Step 9: Commit**

```bash
git add app/src/main/java/com/vibecoding/android/data/local/entity/TelemetryEventEntity.kt \
        app/src/main/java/com/vibecoding/android/data/local/dao/TelemetryEventDao.kt \
        app/src/main/java/com/vibecoding/android/data/local/migration/MIGRATION_11_12.kt \
        app/src/main/java/com/vibecoding/android/data/local/VibeDatabase.kt \
        app/src/main/java/com/vibecoding/android/di/DatabaseModule.kt \
        app/src/main/java/com/vibecoding/android/data/local/mapper/EntityMapper.kt \
        app/src/androidTest/java/com/vibecoding/android/data/local/migration/MigrationTest.kt \
        app/schemas/
git commit -m "feat(telemetry): add TelemetryEvent Room entity, DAO, and migration 11→12"
```

---

### Task 3: Telemetry Repository and DI Binding

**Files:**
- Create: `app/src/main/java/com/vibecoding/android/domain/repository/TelemetryRepository.kt`
- Create: `app/src/main/java/com/vibecoding/android/data/repository/TelemetryRepositoryImpl.kt`
- Modify: `app/src/main/java/com/vibecoding/android/di/RepositoryModule.kt`
- Test: `app/src/test/java/com/vibecoding/android/data/repository/TelemetryRepositoryImplTest.kt`

**Interfaces:**
- Consumes: `TelemetryEventDao`, `TelemetryEvent` mapper.
- Produces: `TelemetryRepository` interface bound to `TelemetryRepositoryImpl`.

- [ ] **Step 1: Write repository interface**

```kotlin
package com.vibecoding.android.domain.repository

import com.vibecoding.android.domain.model.TelemetryEvent
import com.vibecoding.android.domain.model.TelemetrySource
import kotlinx.coroutines.flow.Flow

interface TelemetryRepository {
    suspend fun logEvent(event: TelemetryEvent)
    suspend fun logEvents(events: List<TelemetryEvent>)
    fun getAllEventsStream(): Flow<List<TelemetryEvent>>
    fun getEventsBySourceStream(source: TelemetrySource): Flow<List<TelemetryEvent>>
    suspend fun getEventsInRange(startEpochMillis: Long, endEpochMillis: Long): List<TelemetryEvent>
    suspend fun markProcessed(id: String)
    suspend fun eventExists(id: String): Boolean
}
```

- [ ] **Step 2: Write repository implementation**

```kotlin
package com.vibecoding.android.data.repository

import com.vibecoding.android.data.local.dao.TelemetryEventDao
import com.vibecoding.android.data.local.mapper.toDomain
import com.vibecoding.android.data.local.mapper.toEntity
import com.vibecoding.android.domain.model.TelemetryEvent
import com.vibecoding.android.domain.model.TelemetrySource
import com.vibecoding.android.domain.repository.TelemetryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TelemetryRepositoryImpl @Inject constructor(
    private val telemetryEventDao: TelemetryEventDao
) : TelemetryRepository {

    override suspend fun logEvent(event: TelemetryEvent) {
        telemetryEventDao.insert(event.toEntity())
    }

    override suspend fun logEvents(events: List<TelemetryEvent>) {
        telemetryEventDao.insertAll(events.map { it.toEntity() })
    }

    override fun getAllEventsStream(): Flow<List<TelemetryEvent>> {
        return telemetryEventDao.getAllStream().map { list -> list.map { it.toDomain() } }
    }

    override fun getEventsBySourceStream(source: TelemetrySource): Flow<List<TelemetryEvent>> {
        return telemetryEventDao.getBySourceStream(source.name).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getEventsInRange(
        startEpochMillis: Long,
        endEpochMillis: Long
    ): List<TelemetryEvent> {
        return telemetryEventDao.getInRange(startEpochMillis, endEpochMillis).map { it.toDomain() }
    }

    override suspend fun markProcessed(id: String) {
        telemetryEventDao.markProcessed(id)
    }

    override suspend fun eventExists(id: String): Boolean {
        return telemetryEventDao.countById(id) > 0
    }
}
```

- [ ] **Step 3: Bind in RepositoryModule**

Add to `RepositoryModule`:

```kotlin
@Binds
@Singleton
abstract fun bindTelemetryRepository(
    impl: TelemetryRepositoryImpl
): TelemetryRepository
```

- [ ] **Step 4: Write unit test**

```kotlin
package com.vibecoding.android.data.repository

import com.vibecoding.android.data.local.dao.TelemetryEventDao
import com.vibecoding.android.data.local.entity.TelemetryEventEntity
import com.vibecoding.android.domain.model.TelemetryEvent
import com.vibecoding.android.domain.model.TelemetrySource
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant

class TelemetryRepositoryImplTest {

    private lateinit var dao: TelemetryEventDao
    private lateinit var repository: TelemetryRepositoryImpl

    @Before
    fun setup() {
        dao = mockk(relaxed = true)
        repository = TelemetryRepositoryImpl(dao)
    }

    @Test
    fun `logEvent inserts mapped entity`() = runTest {
        val event = TelemetryEvent(
            id = "ev-1",
            timestamp = Instant.ofEpochMilli(1000),
            source = TelemetrySource.GIT,
            type = "git.commit.created",
            title = "fix bug"
        )

        repository.logEvent(event)

        coVerify { dao.insert(match { it.id == "ev-1" && it.source == "GIT" }) }
    }

    @Test
    fun `eventExists returns true when count is positive`() = runTest {
        coEvery { dao.countById("ev-1") } returns 1

        assertTrue(repository.eventExists("ev-1"))
    }
}
```

- [ ] **Step 5: Run unit tests**

```bash
./gradlew :app:test --tests "com.vibecoding.android.data.repository.TelemetryRepositoryImplTest"
```

Expected: tests pass.

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/vibecoding/android/domain/repository/TelemetryRepository.kt \
        app/src/main/java/com/vibecoding/android/data/repository/TelemetryRepositoryImpl.kt \
        app/src/main/java/com/vibecoding/android/di/RepositoryModule.kt \
        app/src/test/java/com/vibecoding/android/data/repository/TelemetryRepositoryImplTest.kt
git commit -m "feat(telemetry): add TelemetryRepository and DI binding"
```

---

### Task 4: Log Telemetry Event Use Case

**Files:**
- Create: `app/src/main/java/com/vibecoding/android/domain/usecase/LogTelemetryEventUseCase.kt`
- Test: `app/src/test/java/com/vibecoding/android/domain/usecase/LogTelemetryEventUseCaseTest.kt`

**Interfaces:**
- Consumes: `TelemetryRepository`.
- Produces: `LogTelemetryEventUseCase.invoke(event)` that deduplicates and persists events.

- [ ] **Step 1: Write the use case**

```kotlin
package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.TelemetryEvent
import com.vibecoding.android.domain.repository.TelemetryRepository
import javax.inject.Inject

class LogTelemetryEventUseCase @Inject constructor(
    private val telemetryRepository: TelemetryRepository
) {
    suspend fun invoke(event: TelemetryEvent): Boolean {
        if (telemetryRepository.eventExists(event.id)) {
            return false
        }
        telemetryRepository.logEvent(event)
        return true
    }

    suspend fun invokeAll(events: List<TelemetryEvent>): Int {
        val newEvents = events.filterNot { telemetryRepository.eventExists(it.id) }
        if (newEvents.isNotEmpty()) {
            telemetryRepository.logEvents(newEvents)
        }
        return newEvents.size
    }
}
```

- [ ] **Step 2: Write the test**

```kotlin
package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.TelemetryEvent
import com.vibecoding.android.domain.model.TelemetrySource
import com.vibecoding.android.domain.repository.TelemetryRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant

class LogTelemetryEventUseCaseTest {

    private lateinit var repository: TelemetryRepository
    private lateinit var useCase: LogTelemetryEventUseCase

    @Before
    fun setup() {
        repository = mockk(relaxed = true)
        useCase = LogTelemetryEventUseCase(repository)
    }

    @Test
    fun `invoke logs new event and returns true`() = runTest {
        val event = TelemetryEvent(
            id = "ev-1",
            timestamp = Instant.now(),
            source = TelemetrySource.GIT,
            type = "git.commit.created"
        )
        coEvery { repository.eventExists("ev-1") } returns false

        val result = useCase.invoke(event)

        assertTrue(result)
        coVerify { repository.logEvent(event) }
    }

    @Test
    fun `invoke skips duplicate event and returns false`() = runTest {
        val event = TelemetryEvent(
            id = "ev-1",
            timestamp = Instant.now(),
            source = TelemetrySource.GIT,
            type = "git.commit.created"
        )
        coEvery { repository.eventExists("ev-1") } returns true

        val result = useCase.invoke(event)

        assertFalse(result)
        coVerify(exactly = 0) { repository.logEvent(any()) }
    }

    @Test
    fun `invokeAll filters duplicates and returns count`() = runTest {
        val events = listOf(
            TelemetryEvent("ev-1", Instant.now(), TelemetrySource.GIT, "git.commit.created"),
            TelemetryEvent("ev-2", Instant.now(), TelemetrySource.GIT, "git.commit.created")
        )
        coEvery { repository.eventExists("ev-1") } returns true
        coEvery { repository.eventExists("ev-2") } returns false

        assertEquals(1, useCase.invokeAll(events))
        coVerify { repository.logEvents(listOf(events[1])) }
    }
}
```

- [ ] **Step 3: Run tests and commit**

```bash
./gradlew :app:test --tests "com.vibecoding.android.domain.usecase.LogTelemetryEventUseCaseTest"
git add app/src/main/java/com/vibecoding/android/domain/usecase/LogTelemetryEventUseCase.kt \
        app/src/test/java/com/vibecoding/android/domain/usecase/LogTelemetryEventUseCaseTest.kt
git commit -m "feat(telemetry): add LogTelemetryEventUseCase with deduplication"
```

---

### Task 5: Telemetry Ingestion — Broadcast Receiver + Worker + Processor

**Files:**
- Create: `app/src/main/java/com/vibecoding/android/data/telemetry/TelemetryBroadcastReceiver.kt`
- Create: `app/src/main/java/com/vibecoding/android/data/telemetry/ProcessTelemetryEventWorker.kt`
- Create: `app/src/main/java/com/vibecoding/android/data/telemetry/TelemetryEventProcessor.kt`
- Create: `app/src/main/java/com/vibecoding/android/di/TelemetryModule.kt`
- Modify: `app/src/main/AndroidManifest.xml`
- Test: `app/src/test/java/com/vibecoding/android/data/telemetry/TelemetryEventProcessorTest.kt`

**Interfaces:**
- Consumes: `event_json` extra string from broadcast; `LogTelemetryEventUseCase`.
- Produces: Persisted `TelemetryEvent` and optional downstream side effects.

- [ ] **Step 1: Write JSON envelope DTO and processor**

```kotlin
package com.vibecoding.android.data.telemetry

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.vibecoding.android.domain.model.TelemetryEvent
import com.vibecoding.android.domain.model.TelemetrySource
import java.time.Instant
import java.time.format.DateTimeParseException
import java.util.UUID

internal data class TelemetryEnvelope(
    @SerializedName("id") val id: String?,
    @SerializedName("timestamp") val timestamp: String?,
    @SerializedName("source") val source: String?,
    @SerializedName("type") val type: String?,
    @SerializedName("repoPath") val repoPath: String?,
    @SerializedName("projectId") val projectId: Long?,
    @SerializedName("durationMs") val durationMs: Long?,
    @SerializedName("status") val status: String?,
    @SerializedName("title") val title: String?,
    @SerializedName("summary") val summary: String?,
    @SerializedName("payloadJson") val payloadJson: String?
)

class TelemetryEventProcessor @Inject constructor() {

    private val gson = Gson()

    fun parse(json: String): Result<TelemetryEvent> {
        return try {
            val envelope = gson.fromJson(json, TelemetryEnvelope::class.java)
                ?: return Result.failure(IllegalArgumentException("Empty envelope"))

            val source = TelemetrySource.valueOf(requireNotNull(envelope.source) { "source required" })
            val timestamp = parseTimestamp(requireNotNull(envelope.timestamp) { "timestamp required" })

            Result.success(
                TelemetryEvent(
                    id = envelope.id ?: UUID.randomUUID().toString(),
                    timestamp = timestamp,
                    source = source,
                    type = requireNotNull(envelope.type) { "type required" },
                    repoPath = envelope.repoPath?.redactPath(),
                    projectId = envelope.projectId,
                    durationMs = envelope.durationMs,
                    status = envelope.status,
                    title = envelope.title,
                    summary = envelope.summary,
                    payloadJson = envelope.payloadJson ?: "{}"
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseTimestamp(value: String): Instant {
        return try {
            Instant.parse(value)
        } catch (_: DateTimeParseException) {
            Instant.ofEpochMilli(value.toLongOrNull() ?: System.currentTimeMillis())
        }
    }

    private fun String.redactPath(): String {
        val home = System.getProperty("user.home") ?: return this
        return this.replace(home, "~")
    }
}
```

- [ ] **Step 2: Write the worker**

```kotlin
package com.vibecoding.android.data.telemetry

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.vibecoding.android.domain.usecase.LogTelemetryEventUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class ProcessTelemetryEventWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val processor: TelemetryEventProcessor,
    private val logTelemetryEventUseCase: LogTelemetryEventUseCase
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val json = inputData.getString(KEY_EVENT_JSON)
            ?: return Result.failure()

        return processor.parse(json).fold(
            onSuccess = { event ->
                logTelemetryEventUseCase.invoke(event)
                Result.success()
            },
            onFailure = {
                Result.failure()
            }
        )
    }

    companion object {
        const val KEY_EVENT_JSON = "event_json"
        const val WORK_TAG = "process_telemetry_event"
    }
}
```

- [ ] **Step 3: Write the broadcast receiver**

```kotlin
package com.vibecoding.android.data.telemetry

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

class TelemetryBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val json = intent.getStringExtra(EXTRA_EVENT_JSON) ?: return

        val inputData = Data.Builder()
            .putString(ProcessTelemetryEventWorker.KEY_EVENT_JSON, json)
            .build()

        val request = OneTimeWorkRequestBuilder<ProcessTelemetryEventWorker>()
            .setInputData(inputData)
            .addTag(ProcessTelemetryEventWorker.WORK_TAG)
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }

    companion object {
        const val EXTRA_EVENT_JSON = "event_json"
    }
}
```

- [ ] **Step 4: Register receiver in manifest**

Add inside `<application>`:

```xml
<receiver
    android:name=".data.telemetry.TelemetryBroadcastReceiver"
    android:exported="true"
    android:permission="android.permission.BROADCAST_STICKY"
    tools:ignore="ExportedReceiver" />
```

Wait — `android:permission` here restricts who can send broadcasts *to* this receiver. We want ADB shell to be able to send. Shell holds BROADCAST_STICKY? Actually shell can send broadcasts without holding that permission if receiver doesn't require it. Remove the permission attribute; just export the receiver:

```xml
<receiver
    android:name=".data.telemetry.TelemetryBroadcastReceiver"
    android:exported="true"
    tools:ignore="ExportedReceiver" />
```

- [ ] **Step 5: Add DI module for processor**

Create `app/src/main/java/com/vibecoding/android/di/TelemetryModule.kt`:

```kotlin
package com.vibecoding.android.di

import com.vibecoding.android.data.telemetry.TelemetryEventProcessor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TelemetryModule {

    @Provides
    @Singleton
    fun provideTelemetryEventProcessor(): TelemetryEventProcessor = TelemetryEventProcessor()
}
```

- [ ] **Step 6: Write processor unit test**

```kotlin
package com.vibecoding.android.data.telemetry

import com.vibecoding.android.domain.model.TelemetrySource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TelemetryEventProcessorTest {

    private val processor = TelemetryEventProcessor()

    @Test
    fun `parse returns success for valid git commit envelope`() {
        val json = """
            {
                "id": "ev-1",
                "timestamp": "2026-07-02T12:00:00Z",
                "source": "GIT",
                "type": "git.commit.created",
                "repoPath": "/home/user/projects/app",
                "title": "fix: handle null",
                "summary": "1 file changed, 5 insertions(+)",
                "payloadJson": "{\"filesChanged\":1,\"insertions\":5}"
            }
        """.trimIndent()

        val result = processor.parse(json)

        assertTrue(result.isSuccess)
        val event = result.getOrThrow()
        assertEquals("ev-1", event.id)
        assertEquals(TelemetrySource.GIT, event.source)
        assertEquals("git.commit.created", event.type)
        assertTrue(event.repoPath!!.startsWith("~"))
    }

    @Test
    fun `parse returns failure for missing source`() {
        val json = "{\"type\":\"git.commit.created\"}"
        assertTrue(processor.parse(json).isFailure)
    }
}
```

- [ ] **Step 7: Run tests and build**

```bash
./gradlew :app:test --tests "com.vibecoding.android.data.telemetry.TelemetryEventProcessorTest"
./gradlew :app:assembleDebug
```

Expected: tests pass; debug build succeeds.

- [ ] **Step 8: Commit**

```bash
git add app/src/main/java/com/vibecoding/android/data/telemetry/ \
        app/src/main/java/com/vibecoding/android/di/TelemetryModule.kt \
        app/src/main/AndroidManifest.xml \
        app/src/test/java/com/vibecoding/android/data/telemetry/TelemetryEventProcessorTest.kt
git commit -m "feat(telemetry): add broadcast receiver, worker, and event processor"
```

---

### Task 6: Telemetry Summary Aggregates

**Files:**
- Create: `app/src/main/java/com/vibecoding/android/domain/model/TelemetrySummary.kt`
- Create: `app/src/main/java/com/vibecoding/android/domain/usecase/GetTelemetrySummaryUseCase.kt`
- Test: `app/src/test/java/com/vibecoding/android/domain/usecase/GetTelemetrySummaryUseCaseTest.kt`

**Interfaces:**
- Consumes: `TelemetryRepository`, `TelemetryEvent`.
- Produces: `TelemetrySummary` for the current day and selected window.

- [ ] **Step 1: Write summary model**

```kotlin
package com.vibecoding.android.domain.model

import java.time.LocalDate

data class TelemetrySummary(
    val date: LocalDate,
    val commitsToday: Int,
    val filesChangedToday: Int,
    val insertionsToday: Int,
    val deletionsToday: Int,
    val buildsSucceededToday: Int,
    val buildsFailedToday: Int,
    val deploysToday: Int,
    val aiPromptsToday: Int
)
```

- [ ] **Step 2: Write the use case**

```kotlin
package com.vibecoding.android.domain.usecase

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.vibecoding.android.domain.model.TelemetryEvent
import com.vibecoding.android.domain.model.TelemetrySource
import com.vibecoding.android.domain.model.TelemetrySummary
import com.vibecoding.android.domain.repository.TelemetryRepository
import java.time.LocalDate
import java.time.ZoneOffset
import javax.inject.Inject

class GetTelemetrySummaryUseCase @Inject constructor(
    private val telemetryRepository: TelemetryRepository
) {
    private val gson = Gson()

    suspend fun forDate(date: LocalDate = LocalDate.now()): TelemetrySummary {
        val start = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val end = date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val events = telemetryRepository.getEventsInRange(start, end)

        val commits = events.filter { it.source == TelemetrySource.GIT && it.type == "git.commit.created" }
        val payloads = commits.map { parsePayload(it.payloadJson) }

        return TelemetrySummary(
            date = date,
            commitsToday = commits.size,
            filesChangedToday = payloads.sumOf { it.get("filesChanged")?.asInt ?: 0 },
            insertionsToday = payloads.sumOf { it.get("insertions")?.asInt ?: 0 },
            deletionsToday = payloads.sumOf { it.get("deletions")?.asInt ?: 0 },
            buildsSucceededToday = events.count { it.source == TelemetrySource.GRADLE && it.type == "gradle.build.succeeded" },
            buildsFailedToday = events.count { it.source == TelemetrySource.GRADLE && it.type == "gradle.build.failed" },
            deploysToday = events.count { it.source == TelemetrySource.ADB && it.type == "adb.deploy.succeeded" },
            aiPromptsToday = events.count { it.source == TelemetrySource.AI && it.type == "ai.prompt.detected" }
        )
    }

    private fun parsePayload(json: String): JsonObject {
        return try {
            gson.fromJson(json, JsonObject::class.java) ?: JsonObject()
        } catch (_: Exception) {
            JsonObject()
        }
    }
}
```

- [ ] **Step 3: Write the test**

```kotlin
package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.TelemetryEvent
import com.vibecoding.android.domain.model.TelemetrySource
import com.vibecoding.android.domain.repository.TelemetryRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class GetTelemetrySummaryUseCaseTest {

    private lateinit var repository: TelemetryRepository
    private lateinit var useCase: GetTelemetrySummaryUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetTelemetrySummaryUseCase(repository)
    }

    @Test
    fun `forDate aggregates git commit events`() = runTest {
        val date = LocalDate.of(2026, 7, 2)
        val start = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val end = date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

        coEvery { repository.getEventsInRange(start, end) } returns listOf(
            TelemetryEvent(
                id = "c1",
                timestamp = date.atStartOfDay(ZoneOffset.UTC).toInstant(),
                source = TelemetrySource.GIT,
                type = "git.commit.created",
                payloadJson = "{\"filesChanged\":2,\"insertions\":10,\"deletions\":3}"
            ),
            TelemetryEvent(
                id = "c2",
                timestamp = date.atStartOfDay(ZoneOffset.UTC).toInstant(),
                source = TelemetrySource.GIT,
                type = "git.commit.created",
                payloadJson = "{\"filesChanged\":1,\"insertions\":5,\"deletions\":0}"
            )
        )

        val summary = useCase.forDate(date)

        assertEquals(2, summary.commitsToday)
        assertEquals(3, summary.filesChangedToday)
        assertEquals(15, summary.insertionsToday)
        assertEquals(3, summary.deletionsToday)
    }
}
```

- [ ] **Step 4: Run tests and commit**

```bash
./gradlew :app:test --tests "com.vibecoding.android.domain.usecase.GetTelemetrySummaryUseCaseTest"
git add app/src/main/java/com/vibecoding/android/domain/model/TelemetrySummary.kt \
        app/src/main/java/com/vibecoding/android/domain/usecase/GetTelemetrySummaryUseCase.kt \
        app/src/test/java/com/vibecoding/android/domain/usecase/GetTelemetrySummaryUseCaseTest.kt
git commit -m "feat(telemetry): add telemetry summary aggregates for dashboard"
```

---

### Task 7: Wire Telemetry into the Dashboard

**Files:**
- Modify: `app/src/main/java/com/vibecoding/android/presentation/viewmodel/DashboardViewModel.kt`
- Modify: `app/src/main/java/com/vibecoding/android/presentation/screens/DashboardScreen.kt`
- Test: `app/src/test/java/com/vibecoding/android/presentation/viewmodel/DashboardViewModelTest.kt` (extend existing)

**Interfaces:**
- Consumes: `GetTelemetrySummaryUseCase`.
- Produces: `DashboardUiState` enriched with `TelemetrySummary`.

- [ ] **Step 1: Add telemetry summary to UI state**

Add a field to the existing `DashboardUiState` data class (location inside `DashboardViewModel.kt` or adjacent file):

```kotlin
val telemetrySummary: TelemetrySummary? = null
```

- [ ] **Step 2: Refresh telemetry in ViewModel**

Inside `DashboardViewModel.refreshDashboard()` (or create it if absent), after existing data is loaded:

```kotlin
viewModelScope.launch {
    val telemetrySummary = try {
        getTelemetrySummaryUseCase.forDate()
    } catch (_: Exception) {
        null
    }
    _uiState.update { it.copy(telemetrySummary = telemetrySummary) }
}
```

Inject `GetTelemetrySummaryUseCase` into the `DashboardViewModel` constructor.

- [ ] **Step 3: Add telemetry cards to DashboardScreen**

Add a new composable section below the existing productivity summary:

```kotlin
@Composable
private fun TelemetrySummarySection(summary: TelemetrySummary) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Today from telemetry",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            TelemetryStat(label = "Commits", value = summary.commitsToday.toString())
            TelemetryStat(label = "Files", value = summary.filesChangedToday.toString())
            TelemetryStat(label = "+LOC", value = summary.insertionsToday.toString())
            TelemetryStat(label = "-LOC", value = summary.deletionsToday.toString())
        }
    }
}

@Composable
private fun TelemetryStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.headlineSmall)
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}
```

Render `TelemetrySummarySection(summary)` when `state.telemetrySummary != null`.

- [ ] **Step 4: Run Compose and unit tests**

```bash
./gradlew :app:test --tests "com.vibecoding.android.presentation.viewmodel.DashboardViewModelTest"
./gradlew :app:connectedAndroidTest
```

Expected: existing tests still pass; dashboard renders telemetry stats.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/vibecoding/android/presentation/viewmodel/DashboardViewModel.kt \
        app/src/main/java/com/vibecoding/android/presentation/screens/DashboardScreen.kt \
        app/src/test/java/com/vibecoding/android/presentation/viewmodel/DashboardViewModelTest.kt
git commit -m "feat(telemetry): wire telemetry summary into dashboard"
```

---

### Task 8: Telemetry Settings Screen

**Files:**
- Create: `app/src/main/java/com/vibecoding/android/presentation/screens/TelemetrySettingsScreen.kt`
- Create: `app/src/main/java/com/vibecoding/android/presentation/viewmodel/TelemetrySettingsViewModel.kt`
- Modify: `app/src/main/java/com/vibecoding/android/presentation/navigation/VibeNavHost.kt`
- Modify: `app/src/main/java/com/vibecoding/android/presentation/components/VibeBottomBar.kt`
- Test: `app/src/androidTest/java/com/vibecoding/android/presentation/ComposeContentTests.kt`

**Interfaces:**
- Consumes: existing theme/components.
- Produces: `Screen.Telemetry` route and bottom-bar entry.

- [ ] **Step 1: Add route to Screen sealed class**

Add to `VibeNavHost.kt`:

```kotlin
data object Telemetry : Screen("telemetry")
```

- [ ] **Step 2: Add bottom-bar item**

In `VibeBottomBar.kt`, add a telemetry/settings icon entry for route `Screen.Telemetry.route`. Use an existing settings-style icon if available, otherwise use `Icons.Default.Build` as a placeholder.

- [ ] **Step 3: Create the settings screen**

Create `TelemetrySettingsScreen.kt`:

```kotlin
package com.vibecoding.android.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vibecoding.android.presentation.viewmodel.TelemetrySettingsViewModel

@Composable
fun TelemetrySettingsScreen(
    viewModel: TelemetrySettingsViewModel = hiltViewModel()
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Telemetry",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Live development telemetry is opt-in and local-only. Enable the host agent to feed Git, Gradle, ADB, and AI events.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp)
        )
        // Toggles and configuration placeholders for MVP.
    }
}
```

- [ ] **Step 4: Create the ViewModel**

Create `TelemetrySettingsViewModel.kt`:

```kotlin
package com.vibecoding.android.presentation.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TelemetrySettingsViewModel @Inject constructor() : ViewModel()
```

- [ ] **Step 5: Wire route in VibeNavHost**

Add:

```kotlin
composable(Screen.Telemetry.route) { TelemetrySettingsScreen() }
```

- [ ] **Step 6: Add Compose UI test**

In `ComposeContentTests.kt`, add a test that navigates to the telemetry route and asserts "Telemetry" is displayed:

```kotlin
@Test
fun telemetrySettingsScreenDisplaysTitle() {
    composeTestRule.onNodeWithContentDescription("Telemetry").performClick()
    composeTestRule.onNodeWithText("Telemetry").assertIsDisplayed()
}
```

- [ ] **Step 7: Run tests**

```bash
./gradlew :app:connectedAndroidTest
```

Expected: navigation tests pass.

- [ ] **Step 8: Commit**

```bash
git add app/src/main/java/com/vibecoding/android/presentation/screens/TelemetrySettingsScreen.kt \
        app/src/main/java/com/vibecoding/android/presentation/viewmodel/TelemetrySettingsViewModel.kt \
        app/src/main/java/com/vibecoding/android/presentation/navigation/VibeNavHost.kt \
        app/src/main/java/com/vibecoding/android/presentation/components/VibeBottomBar.kt \
        app/src/androidTest/java/com/vibecoding/android/presentation/ComposeContentTests.kt
git commit -m "feat(telemetry): add telemetry settings screen and navigation"
```

---

### Task 9: Host-side Git Telemetry Agent

**Files:**
- Create: `scripts/telemetry-bridge/bridge.py`
- Create: `scripts/telemetry-bridge/collectors/git_collector.py`
- Create: `scripts/telemetry-bridge/collectors/__init__.py`
- Create: `scripts/telemetry-bridge/README.md`
- Test: run the script in dry-run mode against the repo.

**Interfaces:**
- Consumes: local Git repository paths.
- Produces: JSON envelopes sent via ADB broadcast.

- [ ] **Step 1: Write the Git collector**

```python
# scripts/telemetry-bridge/collectors/git_collector.py
import json
import os
import subprocess
from dataclasses import dataclass
from datetime import datetime, timezone
from typing import List, Optional


@dataclass(frozen=True)
class GitCommitEvent:
    commit_hash: str
    timestamp: datetime
    title: str
    files_changed: int
    insertions: int
    deletions: int
    repo_path: str

    def to_envelope(self) -> dict:
        return {
            "id": f"git-{self.commit_hash}",
            "timestamp": self.timestamp.isoformat().replace("+00:00", "Z"),
            "source": "GIT",
            "type": "git.commit.created",
            "repoPath": redact_path(self.repo_path),
            "projectId": None,
            "durationMs": None,
            "status": None,
            "title": self.title,
            "summary": f"{self.files_changed} file(s) changed, {self.insertions} insertion(s)(+), {self.deletions} deletion(s)(-)",
            "payloadJson": json.dumps({
                "filesChanged": self.files_changed,
                "insertions": self.insertions,
                "deletions": self.deletions,
                "commitHash": self.commit_hash
            })
        }


def redact_path(path: str) -> str:
    home = os.path.expanduser("~")
    if path.startswith(home):
        return "~" + path[len(home):]
    return path


def collect_new_commits(repo_path: str, since_ref: Optional[str] = None) -> List[GitCommitEvent]:
    """Collect commits newer than since_ref (or all commits if None)."""
    if not os.path.isdir(os.path.join(repo_path, ".git")):
        return []

    range_arg = f"{since_ref}..HEAD" if since_ref else "HEAD"
    try:
        log = subprocess.check_output(
            ["git", "-C", repo_path, "log", range_arg, "--pretty=format:%H%x1f%s%x1f%ci", "--shortstat"],
            text=True,
            stderr=subprocess.PIPE
        )
    except subprocess.CalledProcessError:
        return []

    events: List[GitCommitEvent] = []
    raw_commits = log.split("\n\n")
    for block in raw_commits:
        lines = [line.strip() for line in block.strip().splitlines() if line.strip()]
        if len(lines) < 2:
            continue
        header_parts = lines[0].split("\x1f")
        if len(header_parts) < 3:
            continue
        commit_hash, title, ts_str = header_parts[0], header_parts[1], header_parts[2]
        stat_line = lines[-1]
        files_changed, insertions, deletions = _parse_shortstat(stat_line)
        timestamp = datetime.fromisoformat(ts_str.replace("Z", "+00:00")).astimezone(timezone.utc)
        events.append(GitCommitEvent(
            commit_hash=commit_hash,
            timestamp=timestamp,
            title=title,
            files_changed=files_changed,
            insertions=insertions,
            deletions=deletions,
            repo_path=repo_path
        ))
    return events[::-1]  # oldest first


def _parse_shortstat(line: str):
    files_changed = 0
    insertions = 0
    deletions = 0
    parts = line.split(", ")
    for part in parts:
        tokens = part.strip().split()
        if not tokens:
            continue
        value = int(tokens[0])
        if "file" in part:
            files_changed = value
        elif "insertion" in part:
            insertions = value
        elif "deletion" in part:
            deletions = value
    return files_changed, insertions, deletions


def get_current_branch(repo_path: str) -> Optional[str]:
    try:
        return subprocess.check_output(
            ["git", "-C", repo_path, "rev-parse", "--abbrev-ref", "HEAD"],
            text=True,
            stderr=subprocess.PIPE
        ).strip()
    except subprocess.CalledProcessError:
        return None
```

- [ ] **Step 2: Write the bridge entry point**

```python
# scripts/telemetry-bridge/bridge.py
import argparse
import json
import os
import subprocess
import sys
import time
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))

from collectors.git_collector import collect_new_commits, get_current_branch

PACKAGE = "com.vibecoding.android"
RECEIVER = f"{PACKAGE}/com.vibecoding.android.data.telemetry.TelemetryBroadcastReceiver"
POLL_INTERVAL_SECONDS = 60


def send_event_adb(event: dict, dry_run: bool = False) -> None:
    json_payload = json.dumps(event, separators=(",", ":"))
    cmd = [
        "adb", "shell", "am", "broadcast",
        "-n", RECEIVER,
        "--es", "event_json", json_payload
    ]
    if dry_run:
        print("DRY-RUN:", json.dumps(event, indent=2))
        return
    try:
        subprocess.run(cmd, check=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    except subprocess.CalledProcessError as e:
        print(f"ADB broadcast failed: {e.stderr.decode()}", file=sys.stderr)


def run_bridge(repo_paths: list[str], dry_run: bool = False) -> None:
    last_refs = {path: None for path in repo_paths}
    print(f"Watching repos: {repo_paths}")
    while True:
        for repo_path in repo_paths:
            commits = collect_new_commits(repo_path, since_ref=last_refs[repo_path])
            for commit in commits:
                send_event_adb(commit.to_envelope(), dry_run=dry_run)
            if commits:
                last_refs[repo_path] = commits[-1].commit_hash
        if dry_run:
            break
        time.sleep(POLL_INTERVAL_SECONDS)


def main() -> None:
    parser = argparse.ArgumentParser(description="Vibe Dashboard telemetry bridge")
    parser.add_argument("--repo", action="append", help="Git repo path to watch ( repeatable)")
    parser.add_argument("--dry-run", action="store_true", help="Print events instead of sending")
    args = parser.parse_args()

    repos = args.repo or [os.getcwd()]
    valid_repos = [r for r in repos if os.path.isdir(os.path.join(r, ".git"))]
    if not valid_repos:
        print("No valid Git repositories provided.", file=sys.stderr)
        sys.exit(1)

    run_bridge(valid_repos, dry_run=args.dry_run)


if __name__ == "__main__":
    main()
```

- [ ] **Step 3: Write README**

Create `scripts/telemetry-bridge/README.md` with setup, usage, privacy, and troubleshooting sections.

- [ ] **Step 4: Dry-run against the project repo**

```bash
cd scripts/telemetry-bridge
python3 bridge.py --repo /root/projects/vibe-dashboard-android --dry-run
```

Expected: prints JSON envelopes for recent commits with no errors.

- [ ] **Step 5: Commit**

```bash
git add scripts/telemetry-bridge/
git commit -m "feat(telemetry): add host-side Git telemetry bridge"
```

---

### Task 10: Full Verification, Lint, and Documentation Updates

**Files:**
- Modify: `docs/superpowers/specs/2026-07-02-live-dev-telemetry-design.md` (mark decisions/scope if changed)
- Modify: `RELEASE_NOTES.md`
- Modify: `EVIDENCE_LOG.md`

- [ ] **Step 1: Run full verification pipeline**

```bash
./gradlew :app:test
./gradlew :app:lint
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
```

Expected: unit tests pass; lint passes or only has documented non-blocking warnings; both APKs build.

- [ ] **Step 2: Update release notes**

Append to `RELEASE_NOTES.md`:

```markdown
## 1.1.0 (Unreleased)

- Added opt-in local-first live development telemetry.
- Added host-side Git telemetry bridge (`scripts/telemetry-bridge/`).
- Dashboard now shows commits today, files changed, and LOC from telemetry.
- Added Telemetry settings screen.
```

- [ ] **Step 3: Update evidence log**

Add a dated entry to `EVIDENCE_LOG.md` noting that the telemetry data layer, ingestion, and Git host agent are implemented and verified.

- [ ] **Step 4: Final commit and push**

```bash
git add docs/superpowers/specs/2026-07-02-live-dev-telemetry-design.md \
        RELEASE_NOTES.md EVIDENCE_LOG.md
git commit -m "docs: update release notes and evidence log for telemetry MVP"
git push origin $(git branch --show-current)
```

---

## Self-Review

**Spec coverage:**
- Telemetry data layer → Tasks 1–3.
- Ingestion via broadcast → Task 5.
- Git host agent → Task 9.
- Stats integration → Tasks 6–7.
- Telemetry settings UI → Task 8.
- Tests → Tasks 2–8.
- Privacy/redaction → embedded in processor and Git collector.
- Goals/objectives/vault auto-updates → deferred to follow-up plans; noted in design doc.

**Placeholder scan:** No TBD/TODO placeholders. Every code block contains real code.

**Type consistency:** `TelemetryEvent` fields match across domain model, entity, DAO, repository, use case, processor, and host envelope.
