package com.videomerger.tablet.ui

import org.junit.Assert.*
import org.junit.Test

class ClipReorderTest {
    @Test fun speedIsBoundedAndIncreasesTowardsEdges() {
        fun at(y: Int) = edgeSpeed(y.toFloat(), 600f, 80f)
        assertEquals(-1f, at(-50))
        assertEquals(-.5f, at(40))
        assertEquals(0f, at(300))
        assertEquals(.5f, at(560))
        assertEquals(1f, at(720))
        assertEquals(0f, edgeSpeed(0f, 0f, 0f))
    }
}
