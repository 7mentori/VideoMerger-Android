package com.videomerger.tablet.ui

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
import com.videomerger.tablet.model.VideoClip
import com.videomerger.tablet.util.Formatters

internal val Turn.label get() = when (this) {
    Turn.NONE -> "原始"
    Turn.LEFT -> "左轉 90°"
    Turn.RIGHT -> "右轉 90°"
    Turn.HALF -> "旋轉 180°"
}

@Composable
internal fun ModeSwitch(grid: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(24.dp)).padding(3.dp)) {
        for (mode in listOf(false, true)) {
            Surface(onClick = { change(mode) }, shape = RoundedCornerShape(20.dp),
                color = if (grid == mode) MaterialTheme.colorScheme.primary else Color.Transparent,
                contentColor = if (grid == mode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant) {
                Text(if (mode) "縮圖模式" else "清單模式", Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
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
            Image(bitmap.asImageBitmap(), "影片方向預覽", bounds.rotate(turn.clockwise.toFloat()))
        } else {
            Text(if (preview == null) "讀取中" else "無法取得預覽", color = Color.White)
        }
    }
}

internal fun LazyListScope.galleryRows(
    clips: List<VideoClip>, date: String?, layout: GalleryLayout, reorder: ClipReorder,
    open: (Int) -> Unit, selected: Set<String> = emptySet(),
    toggle: ((String, Boolean) -> Unit)? = null, remove: ((Int) -> Unit)? = null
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
    toggle: ((Boolean) -> Unit)?, open: () -> Unit, remove: (() -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    val rotated = clip.turn != Turn.NONE
    val portrait = clip.outputSize.portrait
    val warningRed = Color(0xFFDC2626)
    val border = when {
        portrait -> BorderStroke(3.dp, warningRed)
        rotated -> BorderStroke(3.dp, Color(0xFFF47B13))
        checked -> BorderStroke(2.dp, colors.primary)
        else -> BorderStroke(1.dp, colors.outlineVariant)
    }
    Surface(onClick = open, modifier = modifier, shape = RoundedCornerShape(14.dp),
        color = colors.surface, border = border) {
        Column(Modifier.padding(6.dp)) {
            Box(Modifier.fillMaxWidth().aspectRatio(16f / 9).clip(RoundedCornerShape(11.dp))) {
                Frame(clip, clip.turn)
                if (portrait) {
                    Icon(
                        Icons.Default.Error, contentDescription = "直式影片，請確認旋轉方向",
                        tint = warningRed,
                        modifier = Modifier.align(Alignment.TopEnd).padding(7.dp)
                            .size(28.dp).background(Color.White, CircleShape)
                    )
                }
                if (remove != null) {
                    IconButton(onClick = remove, modifier = Modifier.align(Alignment.TopStart),
                        colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Black.copy(alpha = .65f))) {
                        Icon(Icons.Default.Delete, "從清單移除", tint = Color.White)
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
                Text(clip.displayName.removeSuffix(".mp4").removePrefix("VID_").substringAfter('_'),
                    Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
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
