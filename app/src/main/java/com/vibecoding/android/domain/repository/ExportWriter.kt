package com.vibecoding.android.domain.repository

/**
 * Writes exported JSON content and returns a shareable URI or path.
 */
interface ExportWriter {

    /**
     * Writes [content] to a local file and returns a URI that can be shared.
     */
    suspend fun write(content: String): String
}
