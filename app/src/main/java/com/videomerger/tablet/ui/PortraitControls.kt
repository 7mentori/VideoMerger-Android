package com.videomerger.tablet.ui

import com.videomerger.tablet.R
import androidx.compose.ui.res.stringResource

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
                Image(bitmap.asImageBitmap(), stringResource(R.string.orientation_preview),
                    Modifier.fillMaxSize().rotate(clip.turn.clockwise.toFloat()))
            } else {
                Text(if (preview == null) stringResource(R.string.loading) else stringResource(R.string.no_preview))
            }
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text(stringResource(R.string.portrait_size, clip.displaySize.width, clip.displaySize.height))
            for ((turn, label) in listOf(Turn.LEFT to stringResource(R.string.rotate_left), Turn.RIGHT to stringResource(R.string.rotate_right))) {
                FilterChip(selected = clip.turn == turn, label = { Text(label) },
                    onClick = { onTurn(if (clip.turn == turn) Turn.NONE else turn) })
            }
        }
    }
}
