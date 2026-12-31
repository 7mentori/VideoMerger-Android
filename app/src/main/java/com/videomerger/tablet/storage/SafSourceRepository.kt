package com.videomerger.tablet.storage

import com.videomerger.tablet.R
import com.videomerger.tablet.localized

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import android.provider.OpenableColumns
import androidx.documentfile.provider.DocumentFile

class SafSourceRepository(private val context: Context) {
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
