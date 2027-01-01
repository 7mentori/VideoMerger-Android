package com.videomerger.tablet.model

import org.junit.Assert.*
import org.junit.Test

class ClipProgressTest {
    @Test fun onlySelectedInputsInActualOrderAreMarked() {
        val tracker = ClipTracker(listOf("c", "b", "d"), setOf("older"))
        val first = tracker.processing(0) { "trim" }
        assertEquals("c", first.active)
        assertEquals("1/3 · same.mp4", first.fileLabel("same.mp4"))
        assertEquals(setOf("older"), first.completed)
        val last = tracker.processing(2) { "rotation" }
        assertEquals("d", last.active)
        assertEquals("3/3 · same.mp4", last.fileLabel("same.mp4"))
        assertEquals(setOf("older", "c", "b"), last.completed)
        assertEquals("rotation", last.reason)
        assertFalse("a" in tracker.finished().completed)
        assertEquals(setOf("older", "c", "b", "d"), tracker.finished().completed)
        assertNull(tracker.finished().active)
        assertEquals("out.mp4", tracker.finished().fileLabel("out.mp4"))
    }

    @Test fun repetitiveProgressDoesNotRebuildOrRegress() {
        val tracker = ClipTracker(listOf("a", "b"), emptySet())
        val second = tracker.processing(1)
        assertFalse(second.isEncoding)
        assertSame(second, tracker.processing(1) { error("repeated") })
        assertSame(second, tracker.processing(0) { error("obsolete") })
        assertEquals("", second.reason)
    }

    @Test fun reasonTracksLanguageChangesDuringExport() {
        var text = "Trim"
        val clip = ClipTracker(listOf("a"), emptySet()).processing(0) { text }
        assertTrue(clip.isEncoding)
        assertEquals("Trim", clip.reason)
        text = "裁切"
        assertEquals(text, clip.reason)
    }
}
