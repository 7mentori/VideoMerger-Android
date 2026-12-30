package com.videomerger.tablet.repository

import org.junit.Assert.*
import org.junit.Test

class ScanMetadataTest {
    @Test fun reuseRequiresSameSourceAndKnownMetadata() {
        val key = ScanMetadata.key("card1", "a.mp4", 100, 20)
        assertNotNull(key)
        assertNotEquals(key, ScanMetadata.key("card2", "a.mp4", 100, 20))
        assertNotEquals(key, ScanMetadata.key("card1", "b.mp4", 100, 20))
        assertNotEquals(key, ScanMetadata.key("card1", "a.mp4", 101, 20))
        assertNotEquals(key, ScanMetadata.key("card1", "a.mp4", 100, 21))
        assertNull(ScanMetadata.key("card1", "a.mp4", 0, 20))
        assertNull(ScanMetadata.key("card1", "a.mp4", 100, 0))
    }

    @Test fun restoresRotationAndFpsAndRejectsIncompleteRecords() {
        val record = "3840,2160,4000000000,60,270"
        val info = requireNotNull(ScanMetadata.decode(record))
        assertEquals(270, info.sourceRotation)
        assertEquals(60, info.frameRate)
        assertEquals(record, ScanMetadata.encode(info))
        assertNull(ScanMetadata.decode("3840,2160"))
        assertNull(ScanMetadata.decode("3840,2160,40,0,90"))
    }
}
