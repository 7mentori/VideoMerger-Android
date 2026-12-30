package com.videomerger.tablet.model

import org.junit.Assert.*
import org.junit.Test

class FrameSizeTest {
    private val landscape = FrameSize(3840, 2160)
    private val portrait = FrameSize(2160, 3840)

    @Test fun orientationUsesDisplayDimensions() {
        assertTrue(portrait.portrait)
        assertTrue(landscape.rotate(90).portrait)
        assertTrue(landscape.rotate(270).portrait)
        assertFalse(portrait.rotate(90).portrait)
        assertFalse(landscape.rotate(180).portrait)
        assertFalse(FrameSize(0, 0).portrait)
        assertFalse(FrameSize(1080, 1080).portrait)
    }

    @Test fun customMergeAcceptsBoth4KOrientations() {
        assertTrue(landscape.is4K)
        assertTrue(portrait.is4K)
        assertFalse(FrameSize(1080, 1920).is4K)
        assertFalse(FrameSize(3840, 3840).is4K)
        for (turn in listOf(Turn.LEFT, Turn.RIGHT)) {
            assertEquals(landscape, landscape.rotate(270).rotate(turn.clockwise))
        }
    }

    @Test fun turnsPreserveResolution() {
        assertEquals(landscape, portrait.rotate(Turn.LEFT.clockwise))
        assertEquals(landscape, portrait.rotate(Turn.RIGHT.clockwise))
        assertEquals(portrait, portrait.rotate(Turn.NONE.clockwise))
        assertNotEquals(landscape, FrameSize(1080, 1920).rotate(90))
        assertEquals(-90, Turn.LEFT.clockwise)
        assertEquals(90, Turn.RIGHT.clockwise)
    }
}
