package com.videomerger.tablet.ui

import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.videomerger.tablet.model.Turn
import com.videomerger.tablet.model.VideoClip
import kotlinx.coroutines.*

internal class FilmstripCache : LruCache<Uri, List<ImageBitmap>>(3)

// One retriever per strip. A cancelled USB read must finish before opening the next clip.
private val frameReader = Dispatchers.IO.limitedParallelism(1)

@Composable
internal fun Filmstrip(clip: VideoClip, turn: Turn, cache: FilmstripCache, length: Long, load: Boolean) {
    val context = LocalContext.current.applicationContext
    val poster = remember(clip.uri) { cache.get(clip.uri) }
    val thumbs = LocalThumbnails.current
    val fallback = remember(clip.uri) { thumbs.peek(clip)?.asImageBitmap() }
    var frames by remember(clip.uri) { mutableStateOf(poster.orEmpty()) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val count = (maxWidth.value / 68).toInt().coerceIn(5, 16)
        LaunchedEffect(clip.uri, length, count, load) {
            if (!load || frames.size == count) return@LaunchedEffect
            delay(350)
            val result = ArrayList<ImageBitmap>(count)
            try {
                withContext(frameReader) {
                    MediaMetadataRetriever().use { reader ->
                        reader.setDataSource(context, clip.uri)
                        val mode = if (clip.width <= 1280 && clip.height <= 1280 && length <= 30000)
                            MediaMetadataRetriever.OPTION_CLOSEST else MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                        for (i in 0 until count) {
                            ensureActive()
                            val timeUs = length * 1000L * (2 * i + 1) / (2 * count)
                            val bitmap = reader.getScaledFrameAtTime(timeUs, mode, 176, 176) ?: break
                            ensureActive()
                            result += bitmap.asImageBitmap()
                            if (i == 0 || i % 4 == 3) {
                                val partial = result.toList()
                                withContext(Dispatchers.Main) { frames = partial }
                            }
                        }
                    }
                }
                frames = result.toList()
                if (result.size == count) cache.put(clip.uri, frames)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Some providers support playback but not frame extraction. Keep the timeline usable.
            }
        }
        val cell = maxWidth / count
        val height = maxHeight
        val sideways = turn.clockwise % 180 != 0
        Row(Modifier.fillMaxSize()) {
            repeat(count) { i ->
                Box(Modifier.weight(1f).fillMaxHeight().clipToBounds()) {
                    val frame = frames.getOrNull(i) ?: frames.lastOrNull() ?: fallback
                    if (frame != null) Image(frame, null,
                        Modifier.requiredSize(if (sideways) height else cell, if (sideways) cell else height)
                            .rotate(turn.clockwise.toFloat()), contentScale = ContentScale.Crop)
                }
            }
        }
    }
}
