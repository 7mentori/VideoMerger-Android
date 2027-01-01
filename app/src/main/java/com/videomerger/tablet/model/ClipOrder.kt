package com.videomerger.tablet.model

internal fun String.isMp4Name() = endsWith(".mp4", ignoreCase = true)

internal fun <T> List<T>.moving(from: Int, to: Int): List<T> {
    if (from == to || from !in indices || to !in indices) return this
    return toMutableList().apply { add(to, removeAt(from)) }
}

internal val shootingOrder = compareBy<VideoClip> { it.parsedName?.date }
    .thenBy { it.parsedName?.hasTime != true }
    .thenBy { it.parsedName?.dateTime }
    .thenBy { it.parsedName?.sequence ?: Int.MAX_VALUE }
    .thenComparator { a, b -> naturalOrder(a.displayName, b.displayName) }

internal fun naturalOrder(a: String, b: String): Int {
    var i = 0
    var j = 0
    while (i < a.length && j < b.length) {
        if (a[i] in '0'..'9' && b[j] in '0'..'9') {
            val startA = i
            val startB = j
            while (i < a.length && a[i] in '0'..'9') i++
            while (j < b.length && b[j] in '0'..'9') j++
            val x = a.substring(startA, i).trimStart('0')
            val y = b.substring(startB, j).trimStart('0')
            if (x.length != y.length) return x.length.compareTo(y.length)
            if (x != y) return x.compareTo(y)
        } else {
            val diff = a[i++].lowercaseChar().compareTo(b[j++].lowercaseChar())
            if (diff != 0) return diff
        }
    }
    return (a.length - i).compareTo(b.length - j).takeIf { it != 0 } ?: a.compareTo(b)
}
