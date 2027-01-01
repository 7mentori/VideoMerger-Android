package com.videomerger.tablet.model

import org.junit.Assert.*
import org.junit.Test

class ClipTrimTest {
    @Test fun untouchedEndPreservesFractionalFrame() {
        val trim = ClipTrim().adjust(true, 2040, 10000)
        assertEquals(ClipTrim(2000), trim)
        assertEquals(8000678L, trim.keptUs(10000678))
        assertFalse(trim.adjust(true, 0, 10000).active)
    }

    @Test fun adjustBothEndsAndRestore() {
        val trim = ClipTrim().adjust(false, 8174, 10032).adjust(true, 2055, 10032)
        assertEquals(ClipTrim(2100, 8200), trim)
        assertEquals(6100000L, trim.keptUs(10032000))
        assertEquals(ClipTrim(2100), trim.adjust(false, 10032, 10032))
    }

    @Test fun handlesCannotCrossOrEraseAnEntireClip() {
        assertEquals(ClipTrim(1800, 2000), ClipTrim(0, 2000).adjust(true, 3500, 4000))
        assertEquals(ClipTrim(900, 1100), ClipTrim(900).adjust(false, 0, 4000))
        assertFalse(ClipTrim().adjust(true, 120, 150).active)
        assertEquals(0L, ClipTrim(1000).keptUs(990000))
    }
}
