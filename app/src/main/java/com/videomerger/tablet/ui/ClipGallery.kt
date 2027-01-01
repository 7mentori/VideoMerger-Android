package com.videomerger.tablet.ui

import com.videomerger.tablet.R
import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import com.videomerger.tablet.model.Turn
import com.videomerger.tablet.model.ClipProgress
import com.videomerger.tablet.model.VideoClip
import com.videomerger.tablet.util.Formatters

internal val Turn.label: String @Composable get() = when (this) {
    Turn.NONE -> stringResource(R.string.original)
    Turn.LEFT -> stringResource(R.string.left)
    Turn.RIGHT -> stringResource(R.string.right)
    Turn.HALF -> stringResource(R.string.half)
}

@Composable
internal fun ModeSwitch(grid: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(24.dp)).padding(3.dp)) {
        for (mode in listOf(false, true)) {
            Surface(onClick = { change(mode) }, shape = RoundedCornerShape(20.dp),
                color = if (grid == mode) MaterialTheme.colorScheme.primary else Color.Transparent,
                contentColor = if (grid == mode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant) {
                Text(if (mode) stringResource(R.string.grid) else stringResource(R.string.list_mode), Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
internal fun Frame(clip: VideoClip, turn: Turn) {
    val preview = rememberFrame(clip)
    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFF12243B)), contentAlignment = Alignment.Center) {
        val bitmap = preview?.getOrNull()
        if (bitmap != null) {
            val sideways = turn == Turn.LEFT || turn == Turn.RIGHT
            val bounds = if (sideways) Modifier.requiredSize(maxHeight, maxWidth) else Modifier.fillMaxSize()
            Image(bitmap.asImageBitmap(), stringResource(R.string.orientation_preview), bounds.rotate(turn.clockwise.toFloat()))
        } else {
            Text(if (preview == null) stringResource(R.string.loading) else stringResource(R.string.no_preview), color = Color.White)
        }
    }
}

internal fun LazyListScope.galleryRows(
    clips: List<VideoClip>, date: String?, layout: GalleryLayout, reorder: ClipReorder,
    open: (Int) -> Unit, selected: Set<String> = emptySet(),
    toggle: ((String, Boolean) -> Unit)? = null, remove: ((Int) -> Unit)? = null,
    progress: ClipProgress? = null
) {
    items(layout.rows(clips.size), key = { "$date-row-$it" }) { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(layout.columns) { column ->
                val index = layout.index(row, column)
                val clip = clips.getOrNull(index)
                if (clip == null) Spacer(Modifier.weight(1f)) else {
                    val uri = clip.uri.toString()
                    ClipTile(clip, index, uri in selected,
                        reorder.cell(date, index, clip, true, Modifier.weight(1f)),
                        processed = progress?.completed?.contains(uri) == true,
                        active = progress?.active == uri,
                        toggle = toggle?.let { fn -> { value -> fn(uri, value) } },
                        open = { open(index) },
                        remove = remove?.let { fn -> { fn(index) } })
                }
            }
        }
    }
}

@Composable
private fun ClipTile(
    clip: VideoClip, index: Int, checked: Boolean, modifier: Modifier,
    processed: Boolean, active: Boolean,
    toggle: ((Boolean) -> Unit)?, open: () -> Unit, remove: (() -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    val rotated = clip.turn != Turn.NONE
    val warning = if (remove == null) clip.orientationWarning else clip.outputSize.portrait
    val warningRed = Color(0xFFDC2626)
    val border = when {
        warning -> BorderStroke(3.dp, warningRed)
        rotated -> BorderStroke(3.dp, Color(0xFFF47B13))
        checked -> BorderStroke(2.dp, colors.primary)
        else -> BorderStroke(1.dp, colors.outlineVariant)
    }
    Surface(onClick = open, modifier = modifier, shape = RoundedCornerShape(14.dp),
        color = colors.surface, border = border) {
        Column(Modifier.padding(6.dp)) {
            Box(Modifier.fillMaxWidth().aspectRatio(16f / 9).clip(RoundedCornerShape(11.dp))) {
                Frame(clip, clip.turn)
                if (processed) Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = .62f)))
                if (active || processed) {
                    Text(stringResource(if (active) R.string.clip_active else R.string.clip_done),
                        color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.align(Alignment.Center)
                            .background(if (active) Color(0xFF115ED7) else Color(0xC00F2037), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp))
                }
                if (warning) {
                    Icon(
                        Icons.Default.Error, contentDescription = stringResource(R.string.angle_review),
                        tint = warningRed,
                        modifier = Modifier.align(Alignment.TopEnd).padding(7.dp)
                            .size(28.dp).background(Color.White, CircleShape)
                    )
                }
                if (remove != null) {
                    IconButton(onClick = remove, modifier = Modifier.align(Alignment.TopStart),
                        colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = .65f))) {
                        Icon(Icons.Default.Delete, stringResource(R.string.remove_from_list), tint = Color.White)
                    }
                } else Checkbox(checked, toggle, modifier = Modifier.align(Alignment.TopStart),
                    colors = CheckboxDefaults.colors(uncheckedColor = Color.White, checkedColor = Color(0xFF1463DC), checkmarkColor = Color.White))
                Text(Formatters.duration(clip.durationUs / 1000L),
                    Modifier.align(Alignment.BottomEnd).padding(5.dp).background(Color.Black.copy(alpha = .76f),
                        RoundedCornerShape(5.dp)).padding(horizontal = 6.dp, vertical = 2.dp),
                    color = Color.White, style = MaterialTheme.typography.labelSmall)
            }
            Row(Modifier.padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text((index + 1).toString().padStart(2, '0'), color = colors.primary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(7.dp))
                val stem = clip.displayName.substringBeforeLast('.')
                Text(if (stem.startsWith("VID_")) stem.removePrefix("VID_").substringAfter('_') else stem,
                    Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            DateSourceLabel(clip.parsedName?.source)
            TrimLabel(clip)
            if (remove == null) OrientationLabel(clip)
            if (clip.issue != null) Text(clip.issue, color = colors.error, style = MaterialTheme.typography.labelMedium)
            if (rotated) {
                Surface(color = Color(0xFFFFDBAC), contentColor = Color(0xFF763000),
                    shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(vertical = 5.dp), horizontalArrangement = Arrangement.Center) {
                        Text(clip.turn.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
