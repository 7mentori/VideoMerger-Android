package com.videomerger.tablet.model

enum class Turn(val clockwise: Int) { NONE(0), LEFT(-90), RIGHT(90) }

data class FrameSize(val width: Int, val height: Int) {
    val is4K get() = (width == 3840 && height == 2160) || (width == 2160 && height == 3840)
    val portrait get() = width > 0 && height > width
    fun rotate(degrees: Int) = if (degrees % 180 == 0) this else FrameSize(height, width)
}
