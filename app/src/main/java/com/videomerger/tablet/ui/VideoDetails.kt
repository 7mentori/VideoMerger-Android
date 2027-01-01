package com.videomerger.tablet.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.videomerger.tablet.R
import com.videomerger.tablet.media.VideoInspector
import com.videomerger.tablet.model.FrameSize
import com.videomerger.tablet.model.Turn
import com.videomerger.tablet.model.VideoClip
import com.videomerger.tablet.model.outputRotation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun OrientationLabel(clip: VideoClip) {
    if (!clip.orientationWarning) return
    val message = when {
        clip.automaticTurn != Turn.NONE && clip.turn == clip.automaticTurn ->
            stringResource(R.string.angle_aligned, clip.sourceRotation)
        clip.sourceRotation != 0 -> stringResource(R.string.angle_metadata, clip.sourceRotation)
        else -> stringResource(R.string.angle_review)
    }
    Text(message, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
}

private data class TrackInfo(
    val extractor: Int?, val retriever: String?, val video: String?, val audio: String?, val date: String?
)

// Read the two Android reports independently, only when the information dialog is opened.
private fun inspectTrack(context: Context, clip: VideoClip): TrackInfo {
    val inspection = VideoInspector.inspect(context, clip.uri, includeSignature = false)
    val track = inspection.videoFormat
    val angle = runCatching { track?.getInteger(MediaFormat.KEY_ROTATION) }.getOrNull()
    val tags = runCatching {
        MediaMetadataRetriever().use { reader ->
            reader.setDataSource(context, clip.uri)
            reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION) to
                reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DATE)
        }
    }.getOrNull()
    return TrackInfo(angle, tags?.first, track?.getString(MediaFormat.KEY_MIME),
        inspection.audioFormat?.getString(MediaFormat.KEY_MIME), tags?.second)
}

private fun FrameSize.dimensions() = "$width × $height"

@Composable
internal fun VideoDetails(clip: VideoClip, turn: Turn, close: () -> Unit) {
    val context = LocalContext.current
    val report by produceState<TrackInfo?>(null, clip.uri) {
        value = withContext(Dispatchers.IO) { inspectTrack(context.applicationContext, clip) }
    }
    val data = report
    val missing = stringResource(R.string.not_reported)
    val title = stringResource(R.string.video_details)
    val rotation = outputRotation(clip.sourceRotation, turn)
    val fields = listOf(
        stringResource(R.string.raw_dimensions) to FrameSize(clip.width, clip.height).dimensions(),
        "MediaExtractor" to (data?.extractor?.let { "$it°" } ?: missing),
        "MediaMetadataRetriever" to (data?.retriever?.let { "$it°" } ?: missing),
        stringResource(R.string.tag_dimensions) to clip.displaySize.dimensions(),
        stringResource(R.string.angle_adjustment) to (if (turn == Turn.NONE) "0°" else turn.label),
        stringResource(R.string.angle_result) to "${clip.displaySize.rotate(turn.clockwise).dimensions()} · $rotation°",
        "FPS" to (clip.frameRate?.toString() ?: missing),
        stringResource(R.string.track_codecs) to "${data?.video ?: missing} · ${data?.audio ?: missing}",
        stringResource(R.string.mp4_date) to (data?.date ?: missing)
    )
    val note = stringResource(when {
        clip.automaticTurn != Turn.NONE && clip.automaticTurn == turn -> R.string.angle_explain
        clip.sourceRotation == 0 -> R.string.angle_unknown
        else -> R.string.angle_applied
    })
    var copied by remember { mutableStateOf(false) }
    AlertDialog(onDismissRequest = close, title = { Text(title) }, text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(clip.displayName, style = MaterialTheme.typography.titleSmall)
            if (data == null) LinearProgressIndicator(Modifier.fillMaxWidth())
            else {
                fields.forEach { (key, value) ->
                    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(key, Modifier.padding(end = 10.dp), style = MaterialTheme.typography.bodySmall)
                        Text(value, style = MaterialTheme.typography.labelLarge)
                    }
                }
                HorizontalDivider()
                Text(note, color = MaterialTheme.colorScheme.primary)
            }
        }
    }, confirmButton = { TextButton(onClick = close) { Text(stringResource(R.string.ok)) } },
        dismissButton = {
            TextButton(enabled = data != null, onClick = {
                val text = clip.displayName + "\n" + fields.joinToString("\n") { "${it.first}  ${it.second}" } + "\n" + note
                context.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText(title, text))
                copied = true
            }) { Text(stringResource(if (copied) R.string.details_copied else R.string.copy_details)) }
        })
}
