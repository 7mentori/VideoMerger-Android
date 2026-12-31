package com.videomerger.tablet.media

import com.videomerger.tablet.model.FrameSize
import com.videomerger.tablet.model.Turn
import com.videomerger.tablet.model.VideoClip

internal data class MergeFormat(
    val size: FrameSize,
    val fps: Int?,
    val signature: String?,
    val turn: Turn = Turn.NONE
)

internal fun List<VideoClip>.mergeIssue(): String? = checkFormats(map {
    MergeFormat(it.outputSize, it.frameRate, it.formatSignature, it.turn)
})

// Use the same rules in the custom list and after reopening the sources for export.
internal fun checkFormats(formats: List<MergeFormat>): String? {
    val first = formats.firstOrNull() ?: return null
    if (formats.any { !it.size.isValid }) return "無法判讀影片解析度。"
    if (formats.any { it.size != first.size }) {
        if (formats.all { it.size == first.size || it.size == first.size.rotate(90) }) {
            return "影片方向不一致，請選擇旋轉方向，讓所有影片同為橫式或直式。"
        }
        return "影片解析度不同，請選擇旋轉後解析度相同的影片。"
    }
    if (formats.any { (it.fps ?: 0) <= 0 }) return "無法判讀影片 FPS。"
    val fps = VideoInspector.normalizeFrameRate(first.fps)
    if (formats.any { VideoInspector.normalizeFrameRate(it.fps) != fps }) {
        return "影片 FPS 不一致，請選擇相同影格率的影片。"
    }
    if (formats.any { it.signature == null }) return "無法判讀影音格式。"
    // Rotation re-encodes the video track. Audio still needs to match.
    if (formats.any { it.turn != Turn.NONE }) {
        if (formats.map { it.signature?.substringAfter("};AUDIO{") }.distinct().size > 1) {
            return "音訊格式不一致，請選擇音訊格式相同的影片。"
        }
    } else if (formats.any { it.signature != first.signature }) {
        return "影音編碼格式不一致，無法直接合併。"
    }
    return null
}
