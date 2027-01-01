package com.videomerger.tablet.ui

import com.videomerger.tablet.R
import androidx.compose.ui.res.stringResource

import android.net.Uri
import android.view.TextureView
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.*
import androidx.media3.exoplayer.ExoPlayer
import com.videomerger.tablet.app.MainViewModel
import com.videomerger.tablet.model.Turn
import com.videomerger.tablet.model.VideoClip
import com.videomerger.tablet.util.Formatters
import kotlinx.coroutines.delay

internal data class PreviewQueue(val clips: List<VideoClip>, val start: Int, val date: String? = null)

@Composable
internal fun PreviewPlayer(
    queue: PreviewQueue, selected: Set<String>, viewModel: MainViewModel, close: () -> Unit
) {
    val cache = LocalThumbnails.current
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var index by remember { mutableIntStateOf(queue.start) }
    val turns = remember { mutableStateMapOf<Uri, Turn>() }
    val includes = remember { mutableStateMapOf<Uri, Boolean>() }
    val removed = remember { mutableStateMapOf<Uri, Boolean>() }
    val clip = queue.clips[index]
    val turn = turns[clip.uri] ?: clip.turn
    var info by remember(clip.uri) { mutableStateOf(false) }
    if (info) VideoDetails(clip, turn) { info = false }
    val custom = queue.date == null
    val player = remember { ExoPlayer.Builder(context.applicationContext).build().apply {
        setAudioAttributes(AudioAttributes.DEFAULT, true)
        setHandleAudioBecomingNoisy(true)
    } }
    var muted by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }
    var ready by remember(clip.uri) { mutableStateOf(false) }
    var firstFrame by remember(clip.uri) { mutableStateOf(false) }
    var failed by remember(clip.uri) { mutableStateOf(false) }
    var canSeek by remember(clip.uri) { mutableStateOf(false) }
    var duration by remember(clip.uri) { mutableLongStateOf(clip.durationUs / 1000L) }
    var position by remember(clip.uri) { mutableLongStateOf(0L) }
    var seeking by remember(clip.uri) { mutableStateOf<Float?>(null) }
    val poster = key(clip.uri) {
        produceState(cache.peek(clip)) {
            if (value == null) value = cache.cachedPoster(clip)
        }.value
    }

    DisposableEffect(player, lifecycle) {
        cache.pause(true)
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) player.pause()
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            player.release()
            cache.pause(false)
        }
    }
    DisposableEffect(clip.uri) {
        val listener = object : Player.Listener {
            override fun onRenderedFirstFrame() { firstFrame = true }
            override fun onPlayerError(error: PlaybackException) {
                failed = true
                player.pause()
            }
            override fun onEvents(player: Player, events: Player.Events) {
                canSeek = player.isCurrentMediaItemSeekable && player.duration > 0
                if (player.duration > 0) duration = player.duration
            }
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY || state == Player.STATE_ENDED) ready = true
                if (state == Player.STATE_ENDED) player.pause()
                if (player.duration > 0) duration = player.duration
            }
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                playing = playWhenReady
            }
        }
        player.pause()
        playing = false
        player.addListener(listener)
        if (clip.hasVideo && clip.isReadable) {
            player.setMediaItem(MediaItem.fromUri(clip.uri))
            player.prepare()
        } else {
            player.clearMediaItems()
            failed = true
        }
        onDispose { player.removeListener(listener) }
    }
    LaunchedEffect(clip.uri) {
        while (true) {
            position = player.currentPosition.coerceAtLeast(0)
            delay(180)
        }
    }

    fun toggle() {
        if (player.playWhenReady) player.pause() else {
            if (player.playbackState == Player.STATE_ENDED) player.seekTo(0)
            player.play()
        }
    }
    fun seek(time: Long) {
        position = time.coerceIn(0L, duration.coerceAtLeast(0L))
        player.seekTo(position)
    }
    Dialog(onDismissRequest = close, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize().padding(8.dp), shape = RoundedCornerShape(22.dp)) {
            BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp)) {
                val wide = maxWidth >= 620.dp
                val videoHeight = (maxHeight - if (wide) 224.dp else 320.dp).coerceAtLeast(160.dp)
                val angles: @Composable () -> Unit = {
                    Turn.entries.forEach { option ->
                        FilterChip(selected = option == turn, onClick = { turns[clip.uri] = option },
                            label = { Text(option.label) }, enabled = !custom || clip.customEligible)
                    }
                }
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(clip.displayName, style = MaterialTheme.typography.titleMedium,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            val size = clip.displaySize.rotate(turn.clockwise)
                            Text("${size.width} × ${size.height}  ·  ${clip.frameRate ?: "?"} FPS  ·  ${Formatters.bytes(clip.sizeBytes)}",
                                style = MaterialTheme.typography.bodySmall)
                        }
                        Text("${index + 1} / ${queue.clips.size}")
                        IconButton(onClick = { player.pause(); info = true }) {
                            Icon(Icons.Default.Info, stringResource(R.string.video_details))
                        }
                        IconButton(onClick = close) { Icon(Icons.Default.Close, stringResource(R.string.dismiss_preview)) }
                    }
                    Row(Modifier.height(videoHeight).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        BoxWithConstraints(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(14.dp))
                            .background(Color.Black).clickable(enabled = !failed) { toggle() },
                            contentAlignment = Alignment.Center) {
                            val size = clip.displaySize
                            val sideways = turn.clockwise % 180 != 0
                            val aspect = if (size.isValid) size.width.toFloat() / size.height else 16f / 9
                            val w = minOf(if (sideways) maxHeight else maxWidth,
                                (if (sideways) maxWidth else maxHeight) * aspect)
                            val bounds = Modifier.requiredSize(w, w / aspect).rotate(turn.clockwise.toFloat())
                            AndroidView(factory = { TextureView(it).also(player::setVideoTextureView) },
                                modifier = bounds, update = { it.keepScreenOn = playing })
                            if (!firstFrame) {
                                Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                                    if (poster != null) Image(poster.asImageBitmap(), null, bounds)
                                }
                            }
                            if (failed) Text(stringResource(R.string.playback_error), color = Color.White,
                                modifier = Modifier.background(Color.Black.copy(alpha = .7f)).padding(10.dp))
                            else if (!ready) CircularProgressIndicator(color = Color.White)
                            else if (!playing) Icon(Icons.Default.PlayCircle, stringResource(R.string.play), tint = Color.White,
                                modifier = Modifier.size(58.dp))
                        }
                        if (wide) {
                            Column(Modifier.padding(start = 12.dp).verticalScroll(rememberScrollState())) { angles() }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(Formatters.duration(seeking?.toLong() ?: position), style = MaterialTheme.typography.labelMedium)
                        Slider(value = seeking ?: position.coerceAtMost(duration).toFloat(),
                            onValueChange = { seeking = it }, valueRange = 0f..duration.coerceAtLeast(1).toFloat(),
                            enabled = !failed && canSeek,
                            onValueChangeFinished = { seeking?.let { seek(it.toLong()) }; seeking = null },
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
                        Text(Formatters.duration(duration), style = MaterialTheme.typography.labelMedium)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        IconButton(onClick = { index-- }, enabled = index > 0) { Icon(Icons.Default.SkipPrevious, stringResource(R.string.previous)) }
                        IconButton(onClick = { seek(position - 5000) }, enabled = !failed && canSeek) {
                            Icon(Icons.Default.Replay5, stringResource(R.string.rewind))
                        }
                        IconButton(onClick = ::toggle, enabled = !failed) {
                            Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, if (playing) stringResource(R.string.pause) else stringResource(R.string.play))
                        }
                        IconButton(onClick = { seek(position + 5000) }, enabled = !failed && canSeek) {
                            Icon(Icons.Default.Forward5, stringResource(R.string.forward))
                        }
                        IconButton(onClick = { index++ }, enabled = index < queue.clips.lastIndex) { Icon(Icons.Default.SkipNext, stringResource(R.string.next_clip)) }
                        IconButton(onClick = { muted = !muted; player.volume = if (muted) 0f else 1f }) {
                            Icon(if (muted) Icons.Default.VolumeOff else Icons.Default.VolumeUp, if (muted) stringResource(R.string.unmute) else stringResource(R.string.mute))
                        }
                    }
                    if (!wide) Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        angles()
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        if (custom) {
                            TextButton(onClick = {
                                if (removed.remove(clip.uri) == null) removed[clip.uri] = true
                            }, modifier = Modifier.weight(1f)) {
                                Text(if (clip.uri in removed) stringResource(R.string.undo_remove) else stringResource(R.string.remove_from_list),
                                    color = MaterialTheme.colorScheme.error)
                            }
                        } else {
                            Checkbox(includes[clip.uri] ?: (clip.uri.toString() in selected), { includes[clip.uri] = it })
                            Text(stringResource(R.string.include), Modifier.weight(1f))
                        }
                        TextButton(onClick = close) { Text(stringResource(R.string.cancel)) }
                        Button(onClick = {
                            viewModel.applyPreview(queue.date, turns, includes, removed.keys)
                            close()
                        }) { Text(if (removed.isEmpty()) stringResource(R.string.apply_changes) else stringResource(R.string.apply_remove, removed.size)) }
                    }
                }
            }
        }
    }
}
