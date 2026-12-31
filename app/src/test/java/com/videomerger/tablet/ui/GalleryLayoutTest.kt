package com.videomerger.tablet.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class GalleryLayoutTest {
    @Test fun rowMajorOrderSurvivesResizeAndPartialRows() {
        assertEquals(4, GalleryLayout(900f).columns)
        for (width in listOf(140f, 460f, 900f, 1340f)) {
            val grid = GalleryLayout(width)
            assertEquals(0, grid.rows(0))
            for (size in listOf(8, 47, 1000)) {
                val indices = (0 until grid.rows(size)).flatMap { row ->
                    (0 until grid.columns).map { grid.index(row, it) }
                }
                assertEquals((0 until size).toList(), indices.filter { it < size })
                assertEquals(true, indices.size - size < grid.columns)
            }
        }
    }
}
