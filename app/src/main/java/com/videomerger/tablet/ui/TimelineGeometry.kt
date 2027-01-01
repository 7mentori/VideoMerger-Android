package com.videomerger.tablet.ui

import kotlin.math.abs
import kotlin.math.roundToLong

internal enum class DragTarget { START, END, PLAYHEAD }

/** All three controls share source time. The handles sit just outside the selected frames. */
internal class TimelineGeometry(val width: Float, val grip: Float, val duration: Long) {
    private val span = (width - 2 * grip).coerceAtLeast(1f)
    fun x(ms: Long) = grip + span * ms.coerceIn(0, duration) / duration
    fun time(x: Float) = (((x - grip) / span).coerceIn(0f, 1f) * duration).roundToLong()

    fun target(x: Float, start: Long, end: Long): DragTarget {
        val left = x(start)
        val right = x(end)
        val inset = minOf(grip * .65f, (right - left) / 4)
        return when {
            x <= left + inset && abs(x - left) <= grip * 1.65f -> DragTarget.START
            x >= right - inset && abs(x - right) <= grip * 1.65f -> DragTarget.END
            else -> DragTarget.PLAYHEAD
        }
    }
}
