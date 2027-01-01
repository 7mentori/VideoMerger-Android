package com.videomerger.tablet.media

import com.videomerger.tablet.R
import com.videomerger.tablet.localized

import com.videomerger.tablet.model.FrameSize
import com.videomerger.tablet.model.Turn
import com.videomerger.tablet.model.VideoClip

internal data class MergeFormat(
    val size: FrameSize,
    val fps: Int?,
    val signature: String?,
    val turn: Turn = Turn.NONE,
    val rotation: Int = 0,
    val trimmed: Boolean = false
)

internal fun List<VideoClip>.mergeIssue(): String? = checkFormats(map {
    MergeFormat(it.outputSize, it.frameRate, it.formatSignature,
        if (it.turn == it.automaticTurn) Turn.NONE else it.turn, it.outputRotation, it.trim.active)
})?.let { localized(it) }

// Use the same rules in the custom list and after reopening the sources for export.
internal fun checkFormats(formats: List<MergeFormat>): Int? {
    val first = formats.firstOrNull() ?: return null
    if (formats.any { !it.size.isValid }) return R.string.resolution_missing
    if (formats.any { it.size != first.size }) {
        if (formats.all { it.size == first.size || it.size == first.size.rotate(90) }) {
            return R.string.orientation_mismatch
        }
        return R.string.resolution_mismatch
    }
    if (formats.any { (it.fps ?: 0) <= 0 }) return R.string.fps_missing
    val fps = VideoInspector.normalizeFrameRate(first.fps)
    if (formats.any { VideoInspector.normalizeFrameRate(it.fps) != fps }) {
        return R.string.fps_mismatch
    }
    if (formats.any { it.signature == null }) return R.string.format_missing
    // Rotating or trimming re-encodes the video track. Audio still needs to match.
    if (formats.any { it.trimmed || it.turn != Turn.NONE || it.rotation != first.rotation }) {
        if (formats.map { it.signature?.substringAfter("};AUDIO{") }.distinct().size > 1) {
            return R.string.audio_mismatch
        }
    } else if (formats.any { it.signature != first.signature }) {
        return R.string.codec_mismatch
    }
    return null
}
