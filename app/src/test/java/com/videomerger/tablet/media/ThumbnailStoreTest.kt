package com.videomerger.tablet.media

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ThumbnailStoreTest {
    @get:Rule val temp = TemporaryFolder()

    @Test fun deletingOneSourceOnlyForgetsItsOwnPreview() {
        val dir = temp.newFolder()
        val store = ThumbnailStore(dir)
        store.write("old", ByteArray(4))
        store.write("keep", ByteArray(16))
        store.remove("old")
        store.remove("old")
        assertFalse(dir.resolve("old").exists())
        assertArrayEquals(ByteArray(16), store.read("keep"))
        assertEquals(16L to 1, store.stats())
    }

    @Test fun evictsLeastRecentlyReadAndHonorsBudget() {
        val thumbnails = ThumbnailStore(temp.newFolder(), 8)
        thumbnails.write("a", ByteArray(4))
        thumbnails.write("b", ByteArray(4))
        assertArrayEquals(ByteArray(4), thumbnails.read("a"))
        thumbnails.write("c", ByteArray(4))
        assertNull(thumbnails.read("b"))
        assertNotNull(thumbnails.read("a"))
        thumbnails.write("big", ByteArray(9))
        assertEquals(8L to 2, thumbnails.stats())
        thumbnails.write("c", ByteArray(1))
        assertEquals(5L to 2, thumbnails.stats())
    }

    @Test fun clearRemovesStaleSessionFilesWithoutTouchingOtherCaches() {
        val other = temp.newFile("other")
        val dir = temp.newFolder("thumbs")
        val store = ThumbnailStore(dir)
        store.write("key", ByteArray(42))
        dir.resolve("old").writeText("stale")
        store.clear()
        assertTrue(other.isFile)
        assertFalse(dir.exists())
        assertEquals(0L to 0, store.stats())
        store.write("new", ByteArray(3))
        dir.resolve("new").delete()
        assertNull(store.read("new"))
        assertEquals(0L to 0, store.stats())
    }
}
