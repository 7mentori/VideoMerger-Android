package com.videomerger.tablet.service

import org.junit.Assert.*
import org.junit.Test

class BatchProgressTest {
    @Test fun oneDayHasIntermediateValuesAndWaitsForPublish() {
        val progress = BatchProgress(listOf(200L), listOf(0L))
        assertEquals(0, progress.percent(0, 0.0))
        assertEquals(25, progress.percent(0, mediaFraction(50, 200, 0, 0, 0, 2)))
        assertEquals(50, progress.percent(0, 0.5))
        assertEquals(50, progress.percent(0, 0.49))
        assertEquals(99, progress.percent(0, 1.0))
    }

    @Test fun unequalDaysUseTotalDuration() {
        val progress = BatchProgress(listOf(60L, 180L), listOf(80L, 80L))
        assertEquals(25, progress.percent(0, 1.0))
        assertEquals(25, progress.percent(1, 0.0))
        assertEquals(62, progress.percent(1, 0.5))
    }

    @Test fun missingDurationsUseSizeOrClipCount() {
        val progress = BatchProgress(listOf(0L, 0L), listOf(300L, 100L))
        assertEquals(37, progress.percent(0, mediaFraction(0, 0, 150, 300, 0, 2)))
        assertEquals(87, progress.percent(1, mediaFraction(0, 0, 0, 0, 1, 2)))
    }
}
