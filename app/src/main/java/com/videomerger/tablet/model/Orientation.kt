package com.videomerger.tablet.model

/** Android players already apply the track rotation. Only an additional correction goes into Turn. */
internal fun landscapeCorrection(raw: FrameSize, metadata: Int, references: Set<FrameSize>): Turn {
    if (raw !in references || raw.width <= raw.height) return Turn.NONE
    return when (metadata) {
        90 -> Turn.LEFT
        270 -> Turn.RIGHT
        else -> Turn.NONE
    }
}

internal fun List<VideoClip>.orientDaily(): List<VideoClip> {
    val references = filter { it.width > it.height && it.sourceRotation == 0 }
        .mapTo(mutableSetOf()) { FrameSize(it.width, it.height) }
    return map { clip ->
        val extra = landscapeCorrection(FrameSize(clip.width, clip.height), clip.sourceRotation, references)
        clip.copy(turn = extra, automaticTurn = extra)
    }
}

internal fun outputRotation(rotation: Int, extra: Turn) =
    Math.floorMod(rotation + extra.clockwise, 360)

// One MP4 track can carry only one display matrix. Mixed angles need pixel normalization.
internal fun List<VideoClip>.requiresTranscoding(): Boolean {
    val common = firstOrNull()?.outputRotation ?: return false
    return any { it.trim.active || it.outputRotation != common || (it.turn != Turn.NONE && it.turn != it.automaticTurn) }
}
