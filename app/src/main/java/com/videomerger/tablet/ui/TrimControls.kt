package com.videomerger.tablet.ui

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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.videomerger.tablet.R
import com.videomerger.tablet.model.ClipTrim
import com.videomerger.tablet.model.VideoClip
import com.videomerger.tablet.util.Formatters
import kotlin.math.roundToLong

private fun stamp(ms: Long) = Formatters.duration(ms) + "." + (ms / 100 % 10)

@Composable
internal fun TrimLabel(clip: VideoClip) {
    if (clip.trim.active) {
        Text(stringResource(R.string.trim_kept, stamp(clip.keptDurationUs / 1000)),
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
internal fun TrimControls(trim: ClipTrim, duration: Long, enabled: Boolean, pause: () -> Unit, apply: (ClipTrim) -> Unit) {
    // Drag locally. Avoid repeated seeks over USB while a handle is moving.
    var draft by remember(trim, duration) { mutableStateOf(trim) }
    val length = duration.coerceAtLeast(1)
    val end = (draft.endMs ?: length).coerceAtMost(length)
    val start = draft.startMs.coerceAtMost(end - 1)
    val label = stringResource(R.string.trim_range)
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.primaryContainer.copy(alpha = .45f), shape = RoundedCornerShape(14.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val roomy = maxWidth >= 540.dp
            Row(Modifier.fillMaxWidth().padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Default.ContentCut, label, Modifier.size(18.dp), tint = colors.primary)
                if (roomy) Text(label, style = MaterialTheme.typography.labelMedium)
                Text(stamp(start), style = MaterialTheme.typography.labelMedium)
                RangeSlider(
                    value = start.toFloat()..end.toFloat(),
                    onValueChange = { range ->
                        pause()
                        val left = range.start != start.toFloat()
                        val ms = if (left) range.start else range.endInclusive
                        draft = draft.adjust(left, ms.roundToLong(), length)
                    },
                    onValueChangeFinished = { if (draft != trim) apply(draft) },
                    enabled = enabled && duration > ClipTrim.MIN_MS,
                    colors = SliderDefaults.colors(
                        activeTrackColor = colors.primary,
                        inactiveTrackColor = colors.onSurfaceVariant.copy(alpha = .22f),
                        thumbColor = colors.primary
                    ),
                    valueRange = 0f..length.toFloat(),
                    modifier = Modifier.weight(1f).semantics { contentDescription = label }
                )
                Text(stamp(end), style = MaterialTheme.typography.labelMedium)
                if (roomy) Text(stringResource(R.string.trim_kept, stamp(end - start)),
                    style = MaterialTheme.typography.labelMedium, color = colors.primary)
                IconButton(onClick = { apply(ClipTrim()) }, enabled = trim.active) {
                    Icon(Icons.Default.Restore, stringResource(R.string.trim_reset))
                }
            }
        }
    }
}
