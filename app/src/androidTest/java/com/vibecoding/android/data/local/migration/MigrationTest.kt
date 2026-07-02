package com.vibecoding.android.data.local.migration

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vibecoding.android.data.local.VibeDatabase
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    private val testDbName = "migration-test.db"

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        VibeDatabase::class.java.canonicalName,
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    @Throws(IOException::class)
    fun migrate4To5() {
        var db = helper.createDatabase(testDbName, 4)

        // Insert a session in version 4 schema.
        db.execSQL(
            """
            INSERT INTO sessions (
                vibeTypeOrdinal, startedAt, endedAt, preSessionMoodOrdinal,
                postSessionMoodOrdinal, tags, notes, taskCompletionCount
            ) VALUES (0, 1000, 2000, NULL, NULL, '', '', 0)
            """.trimIndent()
        )
        db.close()

        // Re-open with version 5 and provide migrations.
        db = helper.runMigrationsAndValidate(testDbName, 5, true, MIGRATION_4_5)

        // Verify project table exists.
        val projectsCursor = db.query("SELECT COUNT(*) FROM projects")
        assert(projectsCursor.moveToFirst())
        assert(projectsCursor.getInt(0) == 0)
        projectsCursor.close()

        // Verify sessions still have data and projectId column is nullable.
        val sessionsCursor = db.query("SELECT id, projectId FROM sessions")
        assert(sessionsCursor.moveToFirst())
        assert(sessionsCursor.getInt(0) == 1)
        assert(sessionsCursor.isNull(1))
        sessionsCursor.close()

        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate6To7() {
        var db = helper.createDatabase(testDbName, 6)

        // Insert a project to test foreign key reference.
        db.execSQL(
            """
            INSERT INTO projects (name, description, packageName, statusOrdinal, createdAt, updatedAt)
            VALUES ('Vibe Dashboard', 'Android MVP', 'com.vibecoding.android', 0, 1000, 1000)
            """.trimIndent()
        )
        db.close()

        db = helper.runMigrationsAndValidate(testDbName, 7, true, MIGRATION_6_7)

        // Verify notes table exists and is empty.
        val notesCursor = db.query("SELECT COUNT(*) FROM notes")
        assert(notesCursor.moveToFirst())
        assert(notesCursor.getInt(0) == 0)
        notesCursor.close()

        // Verify a note can reference the existing project.
        db.execSQL(
            """
            INSERT INTO notes (title, content, typeOrdinal, tags, projectId, createdAt, updatedAt)
            VALUES ('ADR', 'Use Room', 0, '', 1, 1000, 1000)
            """.trimIndent()
        )
        val noteCursor = db.query("SELECT projectId FROM notes WHERE id = 1")
        assert(noteCursor.moveToFirst())
        assert(noteCursor.getLong(0) == 1L)
        noteCursor.close()

        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate7To8() {
        var db = helper.createDatabase(testDbName, 7)

        // Insert a session to test foreign key reference.
        db.execSQL(
            """
            INSERT INTO sessions (vibeTypeOrdinal, startedAt, endedAt, preSessionMoodOrdinal,
                postSessionMoodOrdinal, tags, notes, taskCompletionCount)
            VALUES (0, 1000, 2000, NULL, NULL, '', '', 0)
            """.trimIndent()
        )
        db.close()

        db = helper.runMigrationsAndValidate(testDbName, 8, true, MIGRATION_7_8)

        // Verify blockers table exists and is empty.
        val blockersCursor = db.query("SELECT COUNT(*) FROM blockers")
        assert(blockersCursor.moveToFirst())
        assert(blockersCursor.getInt(0) == 0)
        blockersCursor.close()

        // Verify a blocker can reference the existing session.
        db.execSQL(
            """
            INSERT INTO blockers (sessionId, categoryOrdinal, description, timeLostMinutes, createdAt)
            VALUES (1, 0, 'Build error', 15, 1000)
            """.trimIndent()
        )
        val blockerCursor = db.query("SELECT sessionId FROM blockers WHERE id = 1")
        assert(blockerCursor.moveToFirst())
        assert(blockerCursor.getLong(0) == 1L)
        blockerCursor.close()

        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate8To9() {
        var db = helper.createDatabase(testDbName, 8)

        // Insert a project to test foreign key reference.
        db.execSQL(
            """
            INSERT INTO projects (name, description, packageName, statusOrdinal, createdAt, updatedAt)
            VALUES ('Vibe Dashboard', 'Android MVP', 'com.vibecoding.android', 0, 1000, 1000)
            """.trimIndent()
        )
        db.close()

        db = helper.runMigrationsAndValidate(testDbName, 9, true, MIGRATION_8_9)

        // Verify build_events table exists and is empty.
        val eventsCursor = db.query("SELECT COUNT(*) FROM build_events")
        assert(eventsCursor.moveToFirst())
        assert(eventsCursor.getInt(0) == 0)
        eventsCursor.close()

        // Verify a build event can reference the existing project.
        db.execSQL(
            """
            INSERT INTO build_events (projectId, outcomeOrdinal, typeOrdinal, durationMs, notes, createdAt)
            VALUES (1, 0, 0, 30000, 'Gradle sync', 1000)
            """.trimIndent()
        )
        val eventCursor = db.query("SELECT projectId FROM build_events WHERE id = 1")
        assert(eventCursor.moveToFirst())
        assert(eventCursor.getLong(0) == 1L)
        eventCursor.close()

        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate9To10() {
        var db = helper.createDatabase(testDbName, 9)

        // Insert a session to verify monotonic timer columns are added.
        db.execSQL(
            """
            INSERT INTO sessions (
                vibeTypeOrdinal, startedAt, endedAt, preSessionMoodOrdinal,
                postSessionMoodOrdinal, tags, notes, taskCompletionCount
            ) VALUES (0, 1000, 2000, NULL, NULL, '', '', 0)
            """.trimIndent()
        )
        db.close()

        db = helper.runMigrationsAndValidate(testDbName, 10, true, MIGRATION_9_10)

        // Verify monotonic columns exist with default values.
        val cursor = db.query(
            "SELECT startedAtMonotonicMs, lastResumeAtMonotonicMs, elapsedBeforePauseMs, isPaused FROM sessions WHERE id = 1"
        )
        assert(cursor.moveToFirst())
        assert(cursor.getLong(0) == 0L)
        assert(cursor.getLong(1) == 0L)
        assert(cursor.getLong(2) == 0L)
        assert(cursor.getInt(3) == 0)
        cursor.close()

        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate10To11() {
        var db = helper.createDatabase(testDbName, 10)

        // Insert a project to test foreign key reference.
        db.execSQL(
            """
            INSERT INTO projects (name, description, packageName, statusOrdinal, createdAt, updatedAt)
            VALUES ('Vibe Dashboard', 'Android MVP', 'com.vibecoding.android', 0, 1000, 1000)
            """.trimIndent()
        )
        db.close()

        db = helper.runMigrationsAndValidate(testDbName, 11, true, MIGRATION_10_11)

        // Verify objectives table exists and is empty.
        val objectivesCursor = db.query("SELECT COUNT(*) FROM objectives")
        assertEquals(true, objectivesCursor.moveToFirst())
        assertEquals(0, objectivesCursor.getInt(0))
        objectivesCursor.close()

        // Verify an objective can reference the existing project.
        db.execSQL(
            """
            INSERT INTO objectives (
                projectId, title, description, statusOrdinal, priorityOrdinal,
                targetDate, completedAt, createdAt, updatedAt
            ) VALUES (1, 'Feature X', 'Description', 0, 1, NULL, NULL, 1000, 1000)
            """.trimIndent()
        )
        val objectiveCursor = db.query("SELECT projectId FROM objectives WHERE id = 1")
        assertEquals(true, objectiveCursor.moveToFirst())
        assertEquals(1L, objectiveCursor.getLong(0))
        objectiveCursor.close()

        db.close()
    }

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

    @Test
    @Throws(IOException::class)
    fun migrateAll() {
        // Test the full migration chain from 1 to 12.
        helper.createDatabase(testDbName, 1).apply { close() }
        Room.databaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            VibeDatabase::class.java,
            testDbName
        )
            .addMigrations(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6,
                MIGRATION_6_7,
                MIGRATION_7_8,
                MIGRATION_8_9,
                MIGRATION_9_10,
                MIGRATION_10_11,
                MIGRATION_11_12
            )
            .build()
            .apply {
                openHelper.writableDatabase.close()
            }
    }
}
