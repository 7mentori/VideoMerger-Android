package com.videomerger.tablet.model

internal fun String.isMp4Name() = endsWith(".mp4", ignoreCase = true)

internal fun <T> List<T>.moving(from: Int, to: Int): List<T> {
    if (from == to || from !in indices || to !in indices) return this
    return toMutableList().apply { add(to, removeAt(from)) }
}

internal val shootingOrder = compareBy<VideoClip> { it.parsedName?.dateTime }
    .thenBy { it.parsedName?.sequence ?: Int.MAX_VALUE }
    .thenBy { it.displayName.lowercase() }
