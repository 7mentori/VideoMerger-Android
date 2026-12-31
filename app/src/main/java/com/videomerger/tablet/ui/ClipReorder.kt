package com.videomerger.tablet.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.videomerger.tablet.model.VideoClip
import com.videomerger.tablet.model.moving
import kotlin.math.roundToInt

internal fun edgeSpeed(y: Float, height: Float, edge: Float): Float {
    val band = minOf(edge, height / 3f)
    if (band <= 0) return 0f
    return when {
        y < band -> (y / band - 1).coerceAtLeast(-1f)
        y > height - band -> ((y - height + band) / band).coerceAtMost(1f)
        else -> 0f
    }
}

internal class ClipReorder {
    private data class Slot(val date: String?, val index: Int)
    private class Cell(var clip: VideoClip, val grid: Boolean, val coordinates: LayoutCoordinates)
    private val cells = mutableMapOf<Slot, Cell>()
    private var origin by mutableStateOf<Slot?>(null)
    private var target by mutableIntStateOf(-1)
    private var dragged by mutableStateOf<VideoClip?>(null)
    private var grid by mutableStateOf(false)
    private var pointer by mutableStateOf(Offset.Zero)
    private var grab = Offset.Zero
    private var width = 0f
    private var lastIndex = -1
    var parent: LayoutCoordinates? = null
    val active get() = origin != null

    fun ordered(date: String?, clips: List<VideoClip>): List<VideoClip> {
        val start = origin ?: return clips
        return if (start.date == date) clips.moving(start.index, target) else clips
    }

    @Composable
    fun cell(date: String?, index: Int, clip: VideoClip, gridMode: Boolean, modifier: Modifier = Modifier): Modifier {
        val slot = Slot(date, index)
        DisposableEffect(slot, gridMode) { onDispose { cells.remove(slot) } }
        SideEffect { cells[slot]?.clip = clip }
        return modifier.onGloballyPositioned {
            cells[slot] = Cell(clip, gridMode, it)
        }.alpha(if (dragged?.uri == clip.uri) .24f else 1f)
    }

    private fun bounds(cell: Cell): Rect? {
        val container = parent?.takeIf { it.isAttached } ?: return null
        if (!cell.coordinates.isAttached) return null
        return container.localBoundingBoxOf(cell.coordinates, clipBounds = false)
    }

    fun start(at: Offset, end: (String?) -> Int) {
        val entry = cells.entries.firstOrNull { bounds(it.value)?.contains(at) == true } ?: return
        val rect = bounds(entry.value) ?: return
        width = rect.width
        lastIndex = end(entry.key.date)
        grab = at - rect.topLeft
        pointer = at
        grid = entry.value.grid
        dragged = entry.value.clip
        target = entry.key.index
        origin = entry.key
    }

    fun move(at: Offset = pointer) {
        val start = origin ?: return
        pointer = at
        val height = parent?.size?.height ?: return
        val hit = Offset(at.x, at.y.coerceIn(0f, (height - 1f).coerceAtLeast(0f)))
        val row = cells.entries.filter {
            if (it.key.date != start.date) false else {
                val rect = bounds(it.value)
                rect != null && hit.y in rect.top..rect.bottom
            }
        }
        // Snap to the nearest tile in the row, including the blank end of a partial row.
        row.minByOrNull { kotlin.math.abs(bounds(it.value)!!.center.x - hit.x) }
            ?.let { target = it.key.index }
    }

    fun speed(edge: Float): Float {
        val start = origin ?: return 0f
        val height = parent?.size?.height?.toFloat() ?: return 0f
        val speed = edgeSpeed(pointer.y, height, edge)
        if (speed == 0f) return 0f
        // Stop at the first/last visible boundary of this date.
        val boundary = if (speed < 0) 0 else lastIndex
        val end = cells[Slot(start.date, boundary)]?.let(::bounds)
        if (end != null && speed < 0 && end.top >= 0f) return 0f
        if (end != null && speed > 0 && end.bottom <= height) return 0f
        return speed
    }

    fun finish(commit: ((String?, Int, Int) -> Unit)? = null) {
        origin?.let { if (it.index != target) commit?.invoke(it.date, it.index, target) }
        origin = null
        dragged = null
    }

    @Composable
    fun FloatingClip() {
        val clip = dragged ?: return
        val density = LocalDensity.current
        Surface(
            Modifier.offset { IntOffset((pointer.x - grab.x).roundToInt(), (pointer.y - grab.y).roundToInt()) }
                .width(with(density) { width.toDp() }).graphicsLayer { scaleX = 1.03f; scaleY = 1.03f },
            shape = RoundedCornerShape(14.dp), shadowElevation = 12.dp,
            border = BorderStroke(3.dp, MaterialTheme.colorScheme.primary),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Column(Modifier.padding(8.dp)) {
                if (grid || clip.displaySize.portrait) {
                    Box(Modifier.fillMaxWidth().heightIn(max = 160.dp).aspectRatio(16f / 9)) { Frame(clip, clip.turn) }
                }
                Text("${target + 1}  ·  ${clip.displayName}", Modifier.padding(8.dp),
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
internal fun ReorderList(
    modifier: Modifier, reorder: ClipReorder, enabled: Boolean,
    commit: (String?, Int, Int) -> Unit, lastIndex: (String?) -> Int,
    state: LazyListState = rememberLazyListState(), content: LazyListScope.() -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current.density
    val latest by rememberUpdatedState(commit)
    val end by rememberUpdatedState(lastIndex)
    LaunchedEffect(reorder.active, density) {
        if (!reorder.active) return@LaunchedEffect
        var last = withFrameMillis { it }
        while (reorder.active) {
            val now = withFrameMillis { it }
            val speed = reorder.speed(68f * density)
            if (speed != 0f) {
                state.scrollBy(speed * density * (now - last).coerceAtMost(48) * .85f)
                reorder.move()
            }
            last = now
        }
    }
    Box(modifier.clipToBounds()) {
        LazyColumn(
            state = state,
            modifier = Modifier.fillMaxSize().onGloballyPositioned { reorder.parent = it }
                .pointerInput(reorder, enabled) {
                    if (!enabled) return@pointerInput
                    try {
                        detectDragGesturesAfterLongPress(
                            onDragStart = {
                                reorder.start(it, end)
                                if (reorder.active) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            onDragCancel = { reorder.finish() },
                            onDragEnd = { reorder.finish(latest) },
                            onDrag = { change, _ ->
                                if (reorder.active) {
                                    change.consume()
                                    reorder.move(change.position)
                                }
                            }
                        )
                    } finally {
                        reorder.finish()
                    }
                },
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
        reorder.FloatingClip()
    }
}
