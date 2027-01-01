package com.videomerger.tablet.storage

import android.net.Uri
import android.provider.DocumentsContract

/** The folder scanner and the file picker can return different URIs for one document. */
internal fun Uri.sameDocument(other: Uri): Boolean {
    if (this == other) return true
    if (authority != other.authority || scheme != other.scheme) return false
    return runCatching {
        DocumentsContract.getDocumentId(this) == DocumentsContract.getDocumentId(other)
    }.getOrDefault(false)
}
