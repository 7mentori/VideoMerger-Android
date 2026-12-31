package com.videomerger.tablet.ui

import android.graphics.Bitmap
import com.videomerger.tablet.media.ThumbnailCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.videomerger.tablet.model.Turn
import com.videomerger.tablet.model.VideoClip
import kotlinx.coroutines.CancellationException

internal val LocalThumbnails = staticCompositionLocalOf<ThumbnailCache> { error("Missing thumbnail cache") }

@Composable
internal fun rememberFrame(clip: VideoClip): Result<Bitmap>? {
    val cache = LocalThumbnails.current
    return key(clip.uri, clip.sizeBytes, clip.durationUs) {
        val preview by produceState(cache.peek(clip)?.let { Result.success(it) }) {
            if (value == null) value = try {
                Result.success(cache.load(clip))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
        preview
    }
}

@Composable
internal fun PortraitControls(clip: VideoClip, onTurn: (Turn) -> Unit) = key(clip.uri) {
    val preview = rememberFrame(clip)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(168.dp), contentAlignment = Alignment.Center) {
            val bitmap = preview?.getOrNull()
            if (bitmap != null) {
                Image(bitmap.asImageBitmap(), "影片方向預覽",
                    Modifier.fillMaxSize().rotate(clip.turn.clockwise.toFloat()))
            } else {
                Text(if (preview == null) "讀取中" else "無法取得預覽")
            }
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text("直式 ${clip.displaySize.width} × ${clip.displaySize.height}")
            for ((turn, label) in listOf(Turn.LEFT to "往左 90 度", Turn.RIGHT to "往右 90 度")) {
                FilterChip(selected = clip.turn == turn, label = { Text(label) },
                    onClick = { onTurn(if (clip.turn == turn) Turn.NONE else turn) })
            }
        }
    }
}
