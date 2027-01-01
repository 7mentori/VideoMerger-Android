package com.videomerger.tablet.ui

import com.videomerger.tablet.R
import androidx.compose.ui.res.stringResource

import android.net.Uri
import android.view.TextureView
import androidx.compose.foundation.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import com.videomerger.tablet.model.ClipTrim
import com.videomerger.tablet.model.VideoClip
import com.videomerger.tablet.util.Formatters
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.videomerger.tablet.service.MergeRuntime
import com.videomerger.tablet.storage.sameDocument

internal data class PreviewQueue(val clips: List<VideoClip>, val start: Int, val date: String? = null)

@Composable
internal fun PreviewPlayer(
    queue: PreviewQueue, selected: Set<String>, viewModel: MainViewModel, close: () -> Unit
) {
    val cache = LocalThumbnails.current
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var initialPage by remember { mutableIntStateOf(queue.start) }
    var clips by remember { mutableStateOf(queue.clips) }
    val pager = key(clips) { rememberPagerState(initialPage = initialPage) { clips.size } }
    val index = pager.settledPage.coerceIn(clips.indices)
    val strips = remember { FilmstripCache() }
    val scope = rememberCoroutineScope()
    val busy by viewModel.isBusy.collectAsState()
    val analyzing by viewModel.isAnalyzing.collectAsState()
    val merge by MergeRuntime.state.collectAsState()
    val canDelete = !busy && !analyzing && !merge.isRunning
    var confirmDelete by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    var deleteFailed by remember { mutableStateOf(false) }
    val turns = remember { mutableStateMapOf<Uri, Turn>() }
    val trims = remember { mutableStateMapOf<Uri, ClipTrim>() }
    val includes = remember { mutableStateMapOf<Uri, Boolean>() }
    val removed = remember { mutableStateMapOf<Uri, Boolean>() }
    val clip = clips[index]
    val turn = turns[clip.uri] ?: clip.turn
    val trim = trims[clip.uri] ?: clip.trim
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
    val end = (trim.endMs ?: duration).coerceIn(1L, duration.coerceAtLeast(1L))
    val start = trim.startMs.coerceAtMost(end - 1)
    var position by remember(clip.uri) { mutableLongStateOf(start) }
    LaunchedEffect(pager.isScrollInProgress) {
        if (pager.isScrollInProgress) player.pause()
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
            player.setMediaItem(MediaItem.fromUri(clip.uri), start)
            player.prepare()
        } else {
            player.clearMediaItems()
            failed = true
        }
        onDispose { player.removeListener(listener) }
    }
    LaunchedEffect(clip.uri, start, end) {
        while (true) {
            position = player.currentPosition.coerceAtLeast(0)
            if (trim.endMs != null && position >= end && player.playWhenReady) {
                player.pause()
                position = end
            }
            delay(if (trim.endMs != null && player.isPlaying) (end - position).coerceIn(16, 75) else 100)
        }
    }

    fun seek(time: Long) {
        position = time.coerceIn(start, end)
        player.seekTo(position)
    }
    fun toggle() {
        if (player.playWhenReady) player.pause() else {
            if (player.playbackState == Player.STATE_ENDED || player.currentPosition !in start until end) seek(start)
            player.play()
        }
    }
    fun navigate(delta: Int) {
        if (index + delta !in clips.indices || pager.isScrollInProgress) return
        player.pause()
        scope.launch { pager.animateScrollToPage(index + delta) }
    }
    Dialog(onDismissRequest = { if (!deleting) close() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        if (confirmDelete) {
            AlertDialog(
                onDismissRequest = { if (!deleting) confirmDelete = false },
                title = { Text(stringResource(R.string.delete_source)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(clip.displayName, style = MaterialTheme.typography.titleMedium)
                        Text(Formatters.duration(clip.durationUs / 1000) + " · " + Formatters.bytes(clip.sizeBytes))
                        Text(stringResource(R.string.delete_source_warning), color = MaterialTheme.colorScheme.error)
                        if (deleting) LinearProgressIndicator(Modifier.fillMaxWidth())
                    }
                },
                dismissButton = { TextButton(onClick = { confirmDelete = false }, enabled = !deleting) {
                    Text(stringResource(R.string.cancel))
                } },
                confirmButton = {
                    Button(enabled = canDelete && !deleting, colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError),
                        onClick = {
                            if (deleting) return@Button
                            deleting = true
                            player.stop()
                            player.clearMediaItems()
                            scope.launch {
                                val success = viewModel.deleteOriginal(clip)
                                deleting = false
                                confirmDelete = false
                                if (!success) {
                                    deleteFailed = true
                                    if (clip.hasVideo && clip.isReadable) {
                                        player.setMediaItem(MediaItem.fromUri(clip.uri), start)
                                        player.prepare()
                                    }
                                    return@launch
                                }
                                val remaining = clips.filterNot { it.uri.sameDocument(clip.uri) }
                                turns.keys.removeAll { it.sameDocument(clip.uri) }
                                trims.keys.removeAll { it.sameDocument(clip.uri) }
                                includes.keys.removeAll { it.sameDocument(clip.uri) }
                                removed.keys.removeAll { it.sameDocument(clip.uri) }
                                if (remaining.isEmpty()) close() else {
                                    strips.remove(clip.uri)
                                    initialPage = index.coerceAtMost(remaining.lastIndex)
                                    clips = remaining
                                }
                            }
                        }) { Text(stringResource(R.string.delete_source)) }
                })
        }
        if (deleteFailed) AlertDialog(onDismissRequest = { deleteFailed = false },
            title = { Text(stringResource(R.string.delete_source)) },
            text = { Text(stringResource(R.string.delete_source_failed)) },
            confirmButton = { TextButton(onClick = { deleteFailed = false }) { Text(stringResource(R.string.ok)) } })
        Surface(Modifier.fillMaxSize().padding(8.dp), shape = RoundedCornerShape(22.dp)) {
            BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp)) {
                val wide = maxWidth >= 620.dp
                val videoHeight = (maxHeight - if (wide) 268.dp else 346.dp).coerceAtLeast(150.dp)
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
                        Text("${index + 1} / ${clips.size}")
                        IconButton(onClick = { player.pause(); confirmDelete = true }, enabled = canDelete && !pager.isScrollInProgress,
                            colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                            Icon(Icons.Default.DeleteForever, stringResource(R.string.delete_source))
                        }
                        IconButton(onClick = { player.pause(); info = true }) {
                            Icon(Icons.Default.Info, stringResource(R.string.video_details))
                        }
                        IconButton(onClick = close) { Icon(Icons.Default.Close, stringResource(R.string.dismiss_preview)) }
                    }
                    Row(Modifier.height(videoHeight).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        HorizontalPager(
                            state = pager, pageSpacing = 10.dp, beyondViewportPageCount = 1,
                            userScrollEnabled = !deleting, key = { clips[it].uri.toString() },
                            modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(14.dp))
                                .background(Color.Black)
                        ) { page ->
                            val item = clips[page]
                            val active = page == index
                            val angle = turns[item.uri] ?: item.turn
                            val poster by produceState(cache.peek(item), item.uri) {
                                if (value == null) value = cache.cachedPoster(item)
                            }
                            BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)
                                .clickable(enabled = active && !failed) { toggle() },
                                contentAlignment = Alignment.Center) {
                                val size = item.displaySize
                                val sideways = angle.clockwise % 180 != 0
                                val aspect = if (size.isValid) size.width.toFloat() / size.height else 16f / 9
                                val w = minOf(if (sideways) maxHeight else maxWidth,
                                    (if (sideways) maxWidth else maxHeight) * aspect)
                                val bounds = Modifier.requiredSize(w, w / aspect).rotate(angle.clockwise.toFloat())
                                // Only the settled page owns a decoder. Neighbours slide in using cached posters.
                                if (active) {
                                    AndroidView(factory = {
                                        TextureView(it).apply { isOpaque = false }.also(player::setVideoTextureView)
                                    },
                                        modifier = bounds, onRelease = { player.clearVideoTextureView(it) },
                                        update = { it.keepScreenOn = playing })
                                    // On some GPUs a newly attached TextureView reports its first frame
                                    // before the buffer has been composited into the dialog.
                                    if (!firstFrame || (!playing && position == 0L && start == 0L)) {
                                        poster?.let { Image(it.asImageBitmap(), null, bounds) }
                                    }
                                    if (failed) Text(stringResource(R.string.playback_error), color = Color.White,
                                        modifier = Modifier.background(Color.Black.copy(alpha = .7f)).padding(10.dp))
                                    else if (!ready || !firstFrame) CircularProgressIndicator(color = Color.White)
                                    else if (!playing) Icon(Icons.Default.PlayCircle, stringResource(R.string.play),
                                        tint = Color.White, modifier = Modifier.size(58.dp))
                                } else {
                                    poster?.let { Image(it.asImageBitmap(), null, bounds) }
                                        ?: Text(item.displayName, color = Color.White, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        if (wide) {
                            Column(Modifier.padding(start = 12.dp).verticalScroll(rememberScrollState())) { angles() }
                        }
                    }
                    key(clip.uri) {
                        ClipTimeline(clip, turn, strips, trim, duration, position,
                            enabled = !failed && canSeek && !pager.isScrollInProgress && !deleting,
                            editable = !custom || clip.customEligible,
                            pause = { player.pause() }, seek = ::seek, preview = { player.seekTo(it) },
                            apply = { changed ->
                                player.pause()
                                trims[clip.uri] = changed
                                position = changed.startMs
                                player.seekTo(position)
                            })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        IconButton(onClick = { navigate(-1) }, enabled = index > 0) { Icon(Icons.Default.SkipPrevious, stringResource(R.string.previous)) }
                        IconButton(onClick = { seek(position - 5000) }, enabled = !failed && canSeek) {
                            Icon(Icons.Default.Replay5, stringResource(R.string.rewind))
                        }
                        IconButton(onClick = ::toggle, enabled = !failed) {
                            Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, if (playing) stringResource(R.string.pause) else stringResource(R.string.play))
                        }
                        IconButton(onClick = { seek(position + 5000) }, enabled = !failed && canSeek) {
                            Icon(Icons.Default.Forward5, stringResource(R.string.forward))
                        }
                        IconButton(onClick = { navigate(1) }, enabled = index < clips.lastIndex) { Icon(Icons.Default.SkipNext, stringResource(R.string.next_clip)) }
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
                            viewModel.applyPreview(queue.date, turns, includes, removed.keys, trims)
                            close()
                        }) { Text(if (removed.isEmpty()) stringResource(R.string.apply_changes) else stringResource(R.string.apply_remove, removed.size)) }
                    }
                }
            }
        }
    }
}
