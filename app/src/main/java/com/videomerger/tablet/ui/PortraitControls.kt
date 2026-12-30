package com.videomerger.tablet.ui

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.videomerger.tablet.model.Turn
import com.videomerger.tablet.model.VideoClip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

private val previewSlots = Semaphore(2)

@Composable
internal fun PortraitControls(clip: VideoClip, onTurn: (Turn) -> Unit) = key(clip.uri) {
    val context = LocalContext.current
    val preview by produceState<Result<Bitmap>?>(null, clip.uri) {
        value = previewSlots.withPermit {
            withContext(Dispatchers.IO) {
                runCatching {
                    MediaMetadataRetriever().use {
                        it.setDataSource(context, clip.uri)
                        requireNotNull(it.getScaledFrameAtTime(
                            minOf(1_000_000L, clip.durationUs / 2),
                            MediaMetadataRetriever.OPTION_CLOSEST_SYNC, 480, 480
                        ))
                    }
                }
            }
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(168.dp), contentAlignment = Alignment.Center) {
            val bitmap = preview?.getOrNull()
            if (bitmap != null) {
                Image(bitmap.asImageBitmap(), "影片方向預覽",
                    Modifier.fillMaxSize().rotate(clip.turn.clockwise.toFloat()))
            } else {
                Text(if (preview == null) "載入預覽中…" else "無法取得預覽")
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
