package com.videomerger.tablet.service

/** Use one unit throughout the batch. A completed job consumes its slice even if skipped. */
internal class BatchProgress(durations: List<Long>, sizes: List<Long>) {
    private val weights = when {
        durations.all { it > 0 } -> durations
        sizes.all { it > 0 } -> sizes
        else -> List(durations.size) { 1L }
    }
    private val offsets = weights.runningFold(0.0) { sum, w -> sum + w }
    private var last = 0

    fun percent(job: Int, fraction: Double): Int {
        val covered = offsets[job] + weights[job] * fraction.coerceIn(0.0, 1.0)
        last = (100 * covered / offsets.last()).toInt().coerceIn(last, 99)
        return last
    }
}

internal fun mediaFraction(timeUs: Long, durationUs: Long, bytes: Long, size: Long, clip: Int, count: Int) =
    when {
        durationUs > 0 -> timeUs.toDouble() / durationUs
        size > 0 -> bytes.toDouble() / size
        else -> clip.toDouble() / count
    }.coerceIn(0.0, 1.0)
