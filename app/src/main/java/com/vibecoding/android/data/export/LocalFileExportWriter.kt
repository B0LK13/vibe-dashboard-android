package com.vibecoding.android.data.export

import android.content.Context
import androidx.core.content.FileProvider
import com.vibecoding.android.domain.repository.ExportWriter
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalFileExportWriter @Inject constructor(
    @ApplicationContext private val context: Context
) : ExportWriter {

    override suspend fun write(content: String): String {
        val exportDir = File(context.filesDir, EXPORT_DIR).apply { mkdirs() }
        val timestamp = Instant.now().epochSecond
        val file = File(exportDir, "vibe_dashboard_export_$timestamp.json")
        file.writeText(content)
        return FileProvider.getUriForFile(context, AUTHORITY, file).toString()
    }

    companion object {
        private const val AUTHORITY = "com.vibecoding.android.fileprovider"
        private const val EXPORT_DIR = "exports"
    }
}
