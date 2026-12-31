package com.videomerger.tablet.media

import com.videomerger.tablet.model.FrameSize
import com.videomerger.tablet.model.Turn
import org.junit.Assert.*
import org.junit.Test

class MergeCompatibilityTest {
    private val hd = MergeFormat(FrameSize(1920, 1080), 30, "VIDEO{h264};AUDIO{aac}")
    private val portrait = hd.copy(size = FrameSize(1080, 1920), signature = "VIDEO{portrait};AUDIO{aac}")

    @Test fun acceptsFourMatching1080pFilesAndOtherMatchingSizes() {
        assertNull(checkFormats(List(4) { hd }))
        for (size in listOf(FrameSize(1280, 720), FrameSize(3840, 2160), portrait.size)) {
            assertNull(checkFormats(List(2) { hd.copy(size = size) }))
        }
    }

    @Test fun distinguishesResolutionAndDirection() {
        val mixed = checkFormats(listOf(hd, hd.copy(size = FrameSize(3840, 2160))))
        assertTrue(mixed.orEmpty().contains("解析度"))
        assertTrue(checkFormats(listOf(hd, portrait)).orEmpty().contains("方向"))
        for (turn in listOf(Turn.LEFT, Turn.RIGHT)) {
            val fixed = portrait.copy(size = portrait.size.rotate(turn.clockwise), turn = turn)
            assertNull(checkFormats(listOf(hd, fixed)))
        }
    }

    @Test fun checksFrameRatesEvenWhenRotating() {
        assertNull(checkFormats(listOf(hd, hd.copy(fps = 29))))
        for (fps in listOf(60, null, 0)) {
            assertNotNull(checkFormats(listOf(hd, hd.copy(fps = fps, turn = Turn.HALF))))
        }
    }

    @Test fun requiresMatchingAudioAndValidStreamCopyFormats() {
        assertNotNull(checkFormats(listOf(hd, hd.copy(signature = "VIDEO{hevc};AUDIO{aac}"))))
        assertNotNull(checkFormats(listOf(hd, hd.copy(signature = null))))
        assertNotNull(checkFormats(listOf(hd, hd.copy(turn = Turn.HALF, signature = "VIDEO{h264};AUDIO{pcm}"))))
        assertNull(checkFormats(listOf(hd, hd.copy(turn = Turn.HALF))))
    }
}
