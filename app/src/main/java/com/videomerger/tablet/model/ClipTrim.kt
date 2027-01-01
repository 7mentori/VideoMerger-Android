package com.videomerger.tablet.model

/** Absolute source times. A null end keeps the original end, including fractional frames. */
data class ClipTrim(val startMs: Long = 0L, val endMs: Long? = null) {
    init {
        require(startMs >= 0 && (endMs == null || endMs > startMs))
    }

    val active get() = startMs != 0L || endMs != null

    fun keptUs(sourceUs: Long): Long {
        val end = endMs?.let { it * 1000L } ?: sourceUs
        return (minOf(end, sourceUs) - startMs * 1000L).coerceAtLeast(0L)
    }

    fun adjust(start: Boolean, requestedMs: Long, durationMs: Long): ClipTrim {
        if (durationMs <= MIN_MS) return ClipTrim()
        val end = (endMs ?: durationMs).coerceIn(MIN_MS, durationMs)
        val from = startMs.coerceAtMost(end - MIN_MS)
        val snapped = (requestedMs.coerceIn(0, durationMs) + 50) / 100 * 100
        return if (start) {
            ClipTrim(snapped.coerceAtMost(end - MIN_MS), endMs)
        } else {
            val to = snapped.coerceIn(from + MIN_MS, durationMs)
            ClipTrim(from, to.takeIf { durationMs - it >= 50 && requestedMs < durationMs })
        }
    }

    companion object {
        const val MIN_MS = 200L
    }
}
