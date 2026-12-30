package com.videomerger.tablet.app

import org.junit.Assert.*
import org.junit.Test

class VibrationPatternTest {
    @Test fun singleAndRepeatedPulses() {
        assertEquals(listOf(0L), pulseDelays(1, 400))
        assertEquals(listOf(0L, 400L), pulseDelays(2, 400))
        assertEquals(listOf(0L, 550L, 1100L, 1650L, 2200L), pulseDelays(5, 550))
        assertEquals(10, pulseDelays(10, 400).size)
    }

    @Test fun boundsInvalidPreferences() {
        assertEquals(1, pulseDelays(0, 550).size)
        assertEquals(10, pulseDelays(Int.MAX_VALUE, 550).size)
    }
}
