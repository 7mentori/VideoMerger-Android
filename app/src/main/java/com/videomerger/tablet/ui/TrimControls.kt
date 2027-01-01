package com.videomerger.tablet.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.videomerger.tablet.R
import com.videomerger.tablet.model.ClipTrim
import com.videomerger.tablet.model.VideoClip
import com.videomerger.tablet.util.Formatters
import com.videomerger.tablet.model.Turn
import kotlin.math.abs

private fun stamp(ms: Long) = Formatters.duration(ms) + "." + (ms / 100 % 10)

@Composable
internal fun TrimLabel(clip: VideoClip) {
    if (clip.trim.active) {
        Text(stringResource(R.string.trim_kept, stamp(clip.keptDurationUs / 1000)),
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
internal fun ClipTimeline(
    clip: VideoClip, turn: Turn, strips: FilmstripCache, trim: ClipTrim, duration: Long, position: Long,
    enabled: Boolean, editable: Boolean, pause: () -> Unit, seek: (Long) -> Unit,
    preview: (Long) -> Unit, apply: (ClipTrim) -> Unit
) {
    val length = duration.coerceAtLeast(1)
    val canTrim = enabled && editable && duration > ClipTrim.MIN_MS
    var draft by remember(trim, length) { mutableStateOf(trim) }
    var dragging by remember(trim, length) { mutableStateOf<Long?>(null) }
    val end = (draft.endMs ?: length).coerceIn(1, length)
    val start = draft.startMs.coerceAtMost(end - 1)
    val cursor = (dragging ?: position).coerceIn(start, end)
    val colors = MaterialTheme.colorScheme
    val label = stringResource(R.string.trim_range)
    val startLabel = stringResource(R.string.trim_start)
    val endLabel = stringResource(R.string.trim_end)
    val playLabel = stringResource(R.string.timeline_position)
    val grip = 18.dp
    val currentPreview by rememberUpdatedState(preview)
    val commit by rememberUpdatedState(apply)
    val jump by rememberUpdatedState(seek)
    val textStyle = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace)
    Column(Modifier.fillMaxWidth().padding(top = 6.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val roomy = maxWidth >= 490.dp
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(stamp(cursor) + " / " + stamp(length), style = textStyle, color = colors.primary)
                Spacer(Modifier.weight(1f))
                if (roomy) {
                    Text(stamp(start) + " – " + stamp(end), style = textStyle, color = colors.onSurfaceVariant)
                    Spacer(Modifier.weight(1f))
                }
                Icon(Icons.Default.ContentCut, label, Modifier.size(16.dp), tint = colors.primary)
                Text(stringResource(R.string.trim_kept, stamp(end - start)), style = MaterialTheme.typography.labelMedium)
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).height(66.dp)
                .semantics {
                    contentDescription = playLabel
                    progressBarRangeInfo = ProgressBarRangeInfo(cursor.toFloat(), start.toFloat()..end.toFloat())
                    if (enabled) setProgress { jump(it.toLong()); true }
                    if (canTrim) customActions = listOf(
                        CustomAccessibilityAction(startLabel) { commit(trim.adjust(true, cursor, length)); true },
                        CustomAccessibilityAction(endLabel) { commit(trim.adjust(false, cursor, length)); true }
                    )
                }
                .pointerInput(trim, length, enabled, canTrim, grip) {
                    if (!enabled) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val axis = TimelineGeometry(size.width.toFloat(), grip.toPx(), length)
                        val x0 = down.position.x
                        val target = if (canTrim) axis.target(x0, start, end) else DragTarget.PLAYHEAD
                        var moved = false
                        var lastSeek = -1000L
                        val edge = if (target == DragTarget.START) start else end
                        while (true) {
                            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                            if (change == null || change.isConsumed) {
                                draft = trim
                                dragging = null
                                break
                            }
                            val dx = change.position.x - x0
                            if (!moved && abs(dx) > viewConfiguration.touchSlop) {
                                moved = true
                                pause()
                            }
                            if (moved) {
                                change.consume()
                                if (target == DragTarget.PLAYHEAD) {
                                    dragging = axis.time(change.position.x).coerceIn(start, end)
                                } else {
                                    val left = target == DragTarget.START
                                    draft = trim.adjust(left, axis.time(axis.x(edge) + dx), length)
                                    dragging = if (left) draft.startMs else (draft.endMs ?: length) - 1
                                }
                                if (change.uptimeMillis - lastSeek >= 110) {
                                    dragging?.let(currentPreview)
                                    lastSeek = change.uptimeMillis
                                }
                            }
                            if (!change.pressed) {
                                change.consume()
                                if (moved && target != DragTarget.PLAYHEAD) commit(draft)
                                else jump(axis.time(change.position.x).coerceIn(start, end))
                                dragging = null
                                break
                            }
                        }
                    }
                }) {
                Box(Modifier.fillMaxSize().padding(horizontal = grip, vertical = 8.dp)
                    .clip(RoundedCornerShape(6.dp)).background(Color(0xFF17263C))) {
                    Filmstrip(clip, turn, strips, length, enabled)
                }
                Canvas(Modifier.fillMaxSize()) {
                    val g = grip.toPx()
                    val axis = TimelineGeometry(size.width, g, length)
                    val left = axis.x(start)
                    val right = axis.x(end)
                    val top = 8.dp.toPx()
                    val h = size.height - top * 2
                    val shade = Color.Black.copy(alpha = .66f)
                    drawRect(shade, Offset(g, top), Size((left - g).coerceAtLeast(0f), h))
                    drawRect(shade, Offset(right, top), Size((size.width - g - right).coerceAtLeast(0f), h))
                    val white = if (canTrim) Color.White else Color.LightGray
                    val line = 2.dp.toPx()
                    drawRect(white, Offset(left, top), Size(right - left, line))
                    drawRect(white, Offset(left, top + h - line), Size(right - left, line))
                    for (x in listOf(left - g, right)) {
                        drawRoundRect(Color.Black.copy(alpha = .24f), Offset(x - line, top - line),
                            Size(g + 2 * line, h + 2 * line), CornerRadius(7.dp.toPx()))
                        drawRoundRect(white, Offset(x, top), Size(g, h), CornerRadius(5.dp.toPx()))
                        drawRoundRect(Color(0xFF344761), Offset(x + g / 2 - line / 2, top + h * .29f),
                            Size(line, h * .42f), CornerRadius(line))
                    }
                    val x = axis.x(cursor)
                    val yellow = Color(0xFFFFC438)
                    drawLine(Color.Black.copy(alpha = .65f), Offset(x, 5.dp.toPx()), Offset(x, size.height - 4.dp.toPx()), 5.dp.toPx())
                    drawLine(yellow, Offset(x, 5.dp.toPx()), Offset(x, size.height - 4.dp.toPx()), 3.dp.toPx())
                    drawCircle(yellow, 5.dp.toPx(), Offset(x, 5.dp.toPx()))
                }
            }
            IconButton(onClick = { apply(ClipTrim()) }, enabled = trim.active && enabled) {
                Icon(Icons.Default.Restore, stringResource(R.string.trim_reset))
            }
        }
    }
}
