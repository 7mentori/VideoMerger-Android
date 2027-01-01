package com.videomerger.tablet.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.provider.DocumentsContract
import android.util.LruCache
import com.videomerger.tablet.model.VideoClip
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

internal class ThumbnailCache(private val context: Context) {
    private val memory = object : LruCache<String, Bitmap>(
        minOf(64L * 1024 * 1024, Runtime.getRuntime().maxMemory() / 8).toInt()
    ) {
        override fun sizeOf(key: String, value: Bitmap) = value.allocationByteCount
    }
    private val store = ThumbnailStore(File(context.cacheDir, "gallery-thumbs"))
    private val generation = AtomicLong()
    private val slots = Semaphore(2)
    private val paused = MutableStateFlow(false)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val ready = scope.async { synchronized(sessionLock) {
        active = this@ThumbnailCache
        store.clear()
    } }

    // Serialize startup/exit of consecutive activity sessions that share cacheDir.
    private companion object {
        val sessionLock = Any()
        var active: ThumbnailCache? = null
    }

    private fun key(clip: VideoClip): String {
        val id = runCatching { DocumentsContract.getDocumentId(clip.uri) }.getOrNull()
        val source = if (id == null) clip.uri.toString() else "${clip.uri.authority}:$id"
        return "$source|${clip.displayName}|${clip.sizeBytes}|${clip.durationUs}|${clip.sourceRotation}"
    }

    fun peek(clip: VideoClip): Bitmap? = memory.get(key(clip))
    fun pause(value: Boolean) { paused.value = value }

    suspend fun forget(clip: VideoClip) = withContext(Dispatchers.IO) {
        ready.await()
        synchronized(sessionLock) {
            generation.incrementAndGet()
            val entry = key(clip)
            memory.remove(entry)
            store.remove(fileName(entry))
        }
    }

    private fun fileName(key: String) = MessageDigest.getInstance("SHA-256").digest(key.toByteArray())
        .joinToString("") { "%02x".format(it) } + ".webp"

    // The player may use a disk hit but must never open a second USB stream for a poster.
    suspend fun cachedPoster(clip: VideoClip): Bitmap? = withContext(Dispatchers.IO) {
        ready.await()
        store.read(fileName(key(clip)))?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
    }

    suspend fun load(clip: VideoClip): Bitmap = withContext(Dispatchers.IO) {
        ready.await()
        val key = key(clip)
        val file = fileName(key)
        val epoch = generation.get()
        slots.withPermit {
            memory.get(key)?.let { return@withPermit it }
            val bytes = store.read(file)
            val restored = bytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
            val bitmap = restored ?: run {
                paused.first { !it }
                ensureActive()
                MediaMetadataRetriever().use {
                    it.setDataSource(context, clip.uri)
                    requireNotNull(it.getScaledFrameAtTime(
                        minOf(1_000_000L, clip.durationUs / 2).coerceAtLeast(0L),
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC, 480, 480
                    ))
                }
            }
            val encoded = if (restored == null) ByteArrayOutputStream().use {
                if (bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, 82, it)) it.toByteArray() else null
            } else null
            synchronized(sessionLock) {
                if (active === this@ThumbnailCache && generation.get() == epoch) {
                    memory.put(key, bitmap)
                    if (encoded != null) store.write(file, encoded)
                }
            }
            bitmap
        }
    }

    data class Stats(val ram: Long, val ramLimit: Long, val disk: Long, val diskLimit: Long, val count: Int)
    suspend fun stats() = withContext(Dispatchers.IO) {
        ready.await()
        val (bytes, count) = store.stats()
        Stats(memory.size().toLong(), memory.maxSize().toLong(), bytes, store.limit, count)
    }

    suspend fun clear() = withContext(Dispatchers.IO) {
        ready.await()
        synchronized(sessionLock) {
            generation.incrementAndGet()
            memory.evictAll()
            if (active === this@ThumbnailCache) store.clear()
        }
    }

    fun close() {
        scope.launch {
            ready.await()
            synchronized(sessionLock) {
                memory.evictAll()
                if (active === this@ThumbnailCache) {
                    active = null
                    store.clear()
                }
            }
            scope.cancel()
        }
    }
}
