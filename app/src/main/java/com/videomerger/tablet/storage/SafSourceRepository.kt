package com.videomerger.tablet.storage

import com.videomerger.tablet.R
import com.videomerger.tablet.localized

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import android.provider.OpenableColumns
import androidx.documentfile.provider.DocumentFile
import com.videomerger.tablet.model.VideoClip

class SafSourceRepository(private val context: Context) {
    // Read-only providers remain usable for scanning and merging.
    fun persistAccess(uri: Uri): Boolean {
        val resolver = context.contentResolver
        try {
            resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (_: SecurityException) {
            return false
        }
        try {
            resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        } catch (_: SecurityException) { /* Read-only grant. */ }
        return true
    }

    /** Delete only the confirmed document. Never resolve a path or search by file name. */
    internal fun deleteOriginal(clip: VideoClip): Boolean {
        val uri = clip.uri
        val resolver = context.contentResolver
        if (!DocumentsContract.isDocumentUri(context, uri)) return false
        val columns = arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME,
            Document.COLUMN_MIME_TYPE, Document.COLUMN_SIZE, Document.COLUMN_FLAGS)
        val matches = resolver.query(uri, columns, null, null, null)?.use { cursor ->
            cursor.count == 1 && cursor.moveToFirst() &&
                cursor.getString(0) == DocumentsContract.getDocumentId(uri) &&
                cursor.getString(1) == clip.displayName &&
                clip.displayName.endsWith(".mp4", ignoreCase = true) &&
                cursor.getString(2) != Document.MIME_TYPE_DIR &&
                (clip.sizeBytes <= 0 || cursor.getLong(3) == clip.sizeBytes) &&
                cursor.getInt(4) and Document.FLAG_SUPPORTS_DELETE != 0
        }
        return matches == true && DocumentsContract.deleteDocument(resolver, uri)
    }

    data class ChildFile(val uri: Uri, val name: String, val sizeBytes: Long, val modified: Long)

    fun canReadTree(uri: Uri): Boolean = try {
        val tree = DocumentFile.fromTreeUri(context, uri)
        tree != null && tree.exists() && tree.isDirectory && tree.canRead()
    } catch (_: Exception) {
        false
    }

    fun listFirstLevelMp4(uri: Uri): List<ChildFile> {
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(
            uri, DocumentsContract.getTreeDocumentId(uri)
        )
        val columns = arrayOf(
            Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME,
            Document.COLUMN_MIME_TYPE, Document.COLUMN_SIZE, Document.COLUMN_LAST_MODIFIED
        )
        val cursor = context.contentResolver.query(children, columns, null, null, null)
            ?: throw IllegalStateException(localized(R.string.list_failed))
        return cursor.use {
            val id = it.getColumnIndexOrThrow(Document.COLUMN_DOCUMENT_ID)
            val name = it.getColumnIndexOrThrow(Document.COLUMN_DISPLAY_NAME)
            val mime = it.getColumnIndexOrThrow(Document.COLUMN_MIME_TYPE)
            val size = it.getColumnIndex(Document.COLUMN_SIZE)
            val modified = it.getColumnIndex(Document.COLUMN_LAST_MODIFIED)
            fun number(index: Int) = if (index < 0 || it.isNull(index)) 0L else it.getLong(index)
            val files = mutableListOf<ChildFile>()
            while (it.moveToNext()) {
                val label = it.getString(name) ?: continue
                if (!label.endsWith(".mp4", ignoreCase = true) ||
                    it.getString(mime) == Document.MIME_TYPE_DIR) continue
                val file = DocumentsContract.buildDocumentUriUsingTree(uri, it.getString(id))
                files += ChildFile(file, label, number(size), number(modified))
            }
            files
        }
    }

    fun querySize(uri: Uri): Long {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (index >= 0 && !cursor.isNull(index)) cursor.getLong(index) else 0L
                } else 0L
            } ?: 0L
        } catch (_: Exception) {
            0L
        }
    }
}
