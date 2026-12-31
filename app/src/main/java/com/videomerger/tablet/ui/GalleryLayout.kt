package com.videomerger.tablet.ui

internal class GalleryLayout(widthDp: Float) {
    // 210 dp minimum tile width plus 10 dp between tiles.
    val columns = ((widthDp + 10) / 220).toInt().coerceAtLeast(1)
    fun rows(size: Int) = (size + columns - 1) / columns
    fun index(row: Int, column: Int) = row * columns + column
}
