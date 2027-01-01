package com.videomerger.tablet.media

import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import java.util.Locale

private val mp4Date = DateTimeFormatter.ofPattern("uuuuMMdd'T'HHmmss[.SSS]XX", Locale.ROOT)
    .withResolverStyle(ResolverStyle.STRICT)

internal fun recordingDate(value: String?, zone: ZoneId = ZoneId.systemDefault()): LocalDateTime? {
    if (value.isNullOrBlank()) return null
    val date = runCatching { OffsetDateTime.parse(value, mp4Date) }.getOrNull()
        ?: runCatching { OffsetDateTime.parse(value) }.getOrNull() ?: return null
    // Cameras may leave the MP4 or Unix epoch in place of a recording date.
    if (date.year < 1970 || date.toEpochSecond() == 0L) return null
    return date.atZoneSameInstant(zone).toLocalDateTime()
}
