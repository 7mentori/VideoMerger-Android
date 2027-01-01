package com.videomerger.tablet.media

import java.io.File
import java.util.LinkedHashMap

/** Session-only WebP files. Accessed on IO threads, independently of scan metadata. */
internal class ThumbnailStore(private val directory: File, val limit: Long = 256L * 1024 * 1024) {
    private val sizes = LinkedHashMap<String, Long>(64, 0.75f, true)
    private var used = 0L

    @Synchronized fun read(key: String): ByteArray? {
        val size = sizes[key] ?: return null
        val file = File(directory, key)
        if (file.isFile && file.length() == size) {
            runCatching { file.readBytes() }.getOrNull()?.let { return it }
        }
        used -= sizes.remove(key) ?: 0
        return null
    }

    @Synchronized fun write(key: String, data: ByteArray) {
        if (data.isEmpty() || data.size > limit) return
        directory.mkdirs()
        used -= sizes.remove(key) ?: 0
        while (used + data.size > limit) {
            val oldest = sizes.keys.first()
            File(directory, oldest).delete()
            used -= sizes.remove(oldest) ?: 0
        }
        val file = File(directory, key)
        try {
            file.writeBytes(data)
            sizes[key] = data.size.toLong()
            used += data.size
        } catch (e: java.io.IOException) {
            file.delete()
        }
    }

    @Synchronized fun stats() = used to sizes.size

    @Synchronized fun remove(key: String) {
        used -= sizes.remove(key) ?: 0
        File(directory, key).delete()
    }

    @Synchronized fun clear() {
        sizes.clear()
        used = 0
        directory.listFiles()?.forEach { if (it.isFile) it.delete() }
        directory.delete()
    }
}
