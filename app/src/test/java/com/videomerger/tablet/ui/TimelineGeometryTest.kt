package com.videomerger.tablet.ui

import org.junit.Assert.*
import org.junit.Test

class TimelineGeometryTest {
    private val axis = TimelineGeometry(1040f, 20f, 10000)

    @Test fun endpointsUseOriginalSourceTime() {
        assertEquals(0L, axis.time(-10f))
        assertEquals(10000L, axis.time(1039f))
        assertEquals(5000L, axis.time(520f))
        for (time in 0L..10000L step 17) assertEquals(time, axis.time(axis.x(time)))
    }

    @Test fun eachHandleIsDistinctFromScrubbing() {
        assertEquals(DragTarget.START, axis.target(210f, 2000, 7000))
        assertEquals(DragTarget.END, axis.target(730f, 2000, 7000))
        assertEquals(DragTarget.PLAYHEAD, axis.target(520f, 2000, 7000))
        assertEquals(DragTarget.PLAYHEAD, axis.target(400f, 1000, 8000))
    }

    @Test fun shortSelectionHasTwoIndependentHandles() {
        val short = TimelineGeometry(320f, 18f, 600000)
        assertEquals(DragTarget.START, short.target(151f, 300000, 300200))
        assertEquals(DragTarget.END, short.target(169f, 300000, 300200))
    }
}
