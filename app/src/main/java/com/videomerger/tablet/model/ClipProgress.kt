package com.videomerger.tablet.model

import com.videomerger.tablet.R
import com.videomerger.tablet.localized

/** URI identity is independent of display names, grid positions and unselected files. */
data class ClipProgress(
    val completed: Set<String> = emptySet(),
    val active: String? = null,
    val number: Int = 0,
    val total: Int = 0,
    private val reasonText: (() -> String)? = null
) {
    val reason: String get() = reasonText?.invoke().orEmpty()
    val isEncoding: Boolean get() = reasonText != null
    fun fileLabel(name: String) = if (total > 0) "$number/$total · $name" else name
}

internal class ClipTracker(private val inputs: List<String>, private val previous: Set<String>) {
    private var last = -1
    private var progress = ClipProgress(previous)

    fun processing(index: Int, reason: (() -> String)? = null): ClipProgress {
        require(index in inputs.indices)
        if (index > last) {
            progress = ClipProgress(previous + inputs.take(index), inputs[index], index + 1, inputs.size, reason)
            last = index
        }
        return progress
    }

    fun finished() = ClipProgress(previous + inputs)
}

private data class Edit(val label: Int, val angle: Int? = null) {
    fun text() = if (angle == null) localized(label) else localized(label, angle)
}

private fun VideoClip.editReasons(mixedAngles: Boolean): List<Edit> = buildList {
    if (trim.active) add(Edit(R.string.trim_range))
    when (turn) {
        Turn.LEFT -> add(Edit(R.string.left))
        Turn.RIGHT -> add(Edit(R.string.right))
        Turn.HALF -> add(Edit(R.string.half))
        Turn.NONE -> if (mixedAngles && sourceRotation != 0) add(Edit(R.string.angle_metadata, sourceRotation))
    }
}

// Resolve text at display time so a language change during export also updates the reason.
internal fun encodingReasons(clips: List<VideoClip>): List<() -> String> {
    val mixed = clips.any { it.outputRotation != clips.first().outputRotation }
    val edits = clips.map { it.editReasons(mixed) }
    val group = edits.flatten().distinct()
    return edits.map { own ->
        val label = if (own.isEmpty()) R.string.group_encoding else R.string.clip_encoding
        val reasons = own.ifEmpty { group }
        return@map { localized(label, reasons.joinToString(" · ") { it.text() }) }
    }
}
