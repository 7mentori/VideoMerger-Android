package com.videomerger.tablet.model

import org.junit.Assert.*
import org.junit.Test

class FrameSizeTest {
    private val landscape = FrameSize(3840, 2160)
    private val portrait = FrameSize(2160, 3840)

    @Test fun recoverLandscapeOnlyForMatchingReferenceAndQuarterTurn() {
        val reference = setOf(landscape)
        assertEquals(Turn.LEFT, landscapeCorrection(landscape, 90, reference))
        assertEquals(Turn.RIGHT, landscapeCorrection(landscape, 270, reference))
        assertEquals(Turn.NONE, landscapeCorrection(landscape, 90, emptySet()))
        assertEquals(Turn.NONE, landscapeCorrection(FrameSize(1920, 1080), 90, reference))
        assertEquals(Turn.NONE, landscapeCorrection(portrait, 90, reference))
        assertEquals(Turn.NONE, landscapeCorrection(landscape, 180, reference))
        assertEquals(Turn.NONE, landscapeCorrection(portrait, 0, reference))
    }

    @Test fun rotationAppliedExactlyOnceWithOverride() {
        assertEquals(0, outputRotation(90, Turn.LEFT))
        assertEquals(0, outputRotation(270, Turn.RIGHT))
        assertEquals(90, outputRotation(90, Turn.NONE))
        assertEquals(180, outputRotation(180, Turn.NONE))
        assertEquals(0, outputRotation(180, Turn.HALF))
    }

    @Test fun orientationUsesDisplayDimensions() {
        assertTrue(portrait.portrait)
        assertTrue(landscape.rotate(90).portrait)
        assertTrue(landscape.rotate(270).portrait)
        assertFalse(portrait.rotate(90).portrait)
        assertFalse(landscape.rotate(180).portrait)
        assertFalse(FrameSize(0, 0).portrait)
        assertFalse(FrameSize(1080, 1080).portrait)
    }

    @Test fun acceptsAnyPositiveFrameSize() {
        assertTrue(landscape.isValid)
        assertTrue(portrait.isValid)
        assertTrue(FrameSize(1080, 1920).isValid)
        assertTrue(FrameSize(1920, 1080).isValid)
        assertTrue(FrameSize(1080, 1080).isValid)
        assertFalse(FrameSize(0, 1080).isValid)
        assertFalse(FrameSize(1920, -1).isValid)
        for (turn in listOf(Turn.LEFT, Turn.RIGHT)) {
            assertEquals(landscape, landscape.rotate(270).rotate(turn.clockwise))
        }
    }

    @Test fun halfTurnPreservesBothOrientations() {
        assertEquals(180, Turn.HALF.clockwise)
        assertEquals(landscape, landscape.rotate(Turn.HALF.clockwise))
        assertEquals(portrait, landscape.rotate(90).rotate(Turn.HALF.clockwise))
    }

    @Test fun portraitWarningFollowsOutputAfterCameraAndUserRotation() {
        for (source in listOf(portrait, landscape.rotate(90), FrameSize(1080, 1920))) {
            assertTrue(source.rotate(Turn.NONE.clockwise).portrait)
            assertTrue(source.rotate(Turn.HALF.clockwise).portrait)
            assertFalse(source.rotate(Turn.LEFT.clockwise).portrait)
            assertFalse(source.rotate(Turn.RIGHT.clockwise).portrait)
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
