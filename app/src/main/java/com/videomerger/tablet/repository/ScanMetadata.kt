package com.videomerger.tablet.repository

import com.videomerger.tablet.media.VideoInspector.Inspection

/** Only successful daily scans are cached. Merge preflight always reopens the source. */
internal object ScanMetadata {
    fun key(uri: String, name: String, size: Long, modified: Long): String? {
        if (size <= 0 || modified <= 0) return null
        return "$size:$modified:${uri.length}:$uri$name"
    }

    fun encode(info: Inspection) =
        "${info.width},${info.height},${info.durationUs},${info.frameRate},${info.sourceRotation}"

    fun decode(value: String?): Inspection? {
        val fields = value?.split(',') ?: return null
        if (fields.size != 5) return null
        val width = fields[0].toIntOrNull() ?: return null
        val height = fields[1].toIntOrNull() ?: return null
        val duration = fields[2].toLongOrNull() ?: return null
        val fps = fields[3].toIntOrNull() ?: return null
        val rotation = fields[4].toIntOrNull() ?: return null
        if (width <= 0 || height <= 0 || fps <= 0 || duration < 0) return null
        return Inspection(
            isReadable = true, width = width, height = height, hasVideo = true, hasAudio = true,
            durationUs = duration, videoFormat = null, audioFormat = null,
            frameRate = fps, sourceRotation = rotation
        )
    }
}
