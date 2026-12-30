package com.videomerger.tablet.app

internal val feedbackCounts = 1..10

internal fun pulseDelays(count: Int, intervalMs: Long) =
    List(count.coerceIn(feedbackCounts)) { it * intervalMs }
