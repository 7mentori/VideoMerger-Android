package com.videomerger.tablet.model

enum class Turn(val clockwise: Int) { NONE(0), LEFT(-90), RIGHT(90), HALF(180) }

data class FrameSize(val width: Int, val height: Int) {
    val isValid get() = width > 0 && height > 0
    val portrait get() = width > 0 && height > width
    fun rotate(degrees: Int) = if (degrees % 180 == 0) this else FrameSize(height, width)
}
