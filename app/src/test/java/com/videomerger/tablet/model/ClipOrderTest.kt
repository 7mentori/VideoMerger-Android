package com.videomerger.tablet.model

import org.junit.Assert.*
import org.junit.Test

class ClipOrderTest {
    @Test fun onlyMp4ExtensionIgnoringCase() {
        assertTrue("VID_001.Mp4".isMp4Name())
        assertTrue("video.mp4".isMp4Name())
        listOf("movie.mp4.lrv", "movie.mov", "IMG.jpg", "video", "IMG.mp4 ").forEach {
            assertFalse(it.isMp4Name())
        }
    }

    @Test fun insertionOrderAndInvalidPositions() {
        val original = (1..8).toList()
        val changed = original.moving(6, 1)
        assertEquals(listOf(1, 7, 2, 3, 4, 5, 6, 8), changed)
        assertEquals(original, changed.moving(1, 6))
        assertSame(original, original.moving(-1, 3))
        assertSame(original, original.moving(3, 8))
        assertSame(original, original.moving(2, 2))
        assertEquals(100, (1..100).toList().moving(99, 0).first())
    }
}
