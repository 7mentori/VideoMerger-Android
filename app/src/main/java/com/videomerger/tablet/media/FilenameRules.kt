package com.videomerger.tablet.media

import com.videomerger.tablet.model.DateSource
import com.videomerger.tablet.model.ParsedVideoName
import com.videomerger.tablet.model.isMp4Name
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

data class NameRule(val title: String, val pattern: String, val enabled: Boolean = true) : java.io.Serializable

data class NamingOptions(
    val custom: Boolean = false,
    val embedded: Boolean = true,
    val modified: Boolean = false,
    val customEmbedded: Boolean = false,
    val customModified: Boolean = false,
    val rules: List<NameRule> = luna
) : java.io.Serializable {
    val useEmbedded get() = if (custom) customEmbedded else embedded
    val useModified get() = if (custom) customModified else modified

    companion object {
        val luna = listOf(
            NameRule("Luna Ultra", "VID_{YYYY}{MM}{DD}_{HH}{mm}{ss}_{N}.mp4"),
            NameRule("Luna Ultra · 00", "VID_{YYYY}{MM}{DD}_{HH}{mm}{ss}_00_{N}.mp4")
        )
    }
}

enum class NameError { UNMATCHED, INVALID, AMBIGUOUS }
data class NameMatch(val parsed: ParsedVideoName?, val error: NameError? = null, val rule: String? = null)

private fun readDate(parts: Map<String, String>): ParsedVideoName? {
    return try {
        val year = parts["YYYY"]?.toInt() ?: (2000 + parts.getValue("YY").toInt())
        if (year == 0) return null
        val date = LocalDate.of(year, parts.getValue("MM").toInt(), parts.getValue("DD").toInt())
        val time = LocalTime.of(parts["HH"]?.toInt() ?: 0, parts["mm"]?.toInt() ?: 0,
            parts["ss"]?.toInt() ?: 0, (parts["SSS"]?.toInt() ?: 0) * 1_000_000)
        ParsedVideoName(date, date.atTime(time), parts["N"]?.toIntOrNull() ?: Int.MAX_VALUE,
            false, "HH" in parts)
    } catch (_: DateTimeException) { null }
}

/** Compile only the documented tokens. Everything else is literal, never a user regex. */
class FilenamePattern private constructor(private val tokens: List<String>) {
    companion object {
        val fields = listOf("YYYY", "YY", "MM", "DD", "HH", "mm", "ss", "SSS", "N")
        private val token = Regex("""\{[^{}]*\}|[{}*?]|[^{}*?]+""")

        fun compile(pattern: String): FilenamePattern? {
            if (pattern.length !in 1..256) return null
            val tokens = token.findAll(if (pattern.isMp4Name()) pattern.dropLast(4) else pattern)
                .map { it.value }.toList()
            if (tokens.any { it == "{" || it == "}" }) return null
            val keys = tokens.filter { it.startsWith('{') }.map { it.drop(1).dropLast(1) }
            if (keys.any { it !in fields } || keys.distinct().size != keys.size ||
                ("YYYY" in keys) == ("YY" in keys) || "MM" !in keys || "DD" !in keys ||
                ("HH" in keys) != ("mm" in keys) || ("ss" in keys && "mm" !in keys) ||
                ("SSS" in keys && "ss" !in keys)) return null
            return FilenamePattern(tokens)
        }
    }

    fun match(name: String): NameMatch {
        val miss = NameMatch(null, NameError.UNMATCHED)
        if (!name.isMp4Name()) return miss
        val s = name.dropLast(4)
        val values = mutableMapOf<String, String>()
        // Remember dead ends to bound wildcard matching even on long repeated strings.
        val dead = mutableSetOf<Pair<Int, Int>>()
        fun visit(i: Int, pos: Int): Boolean {
            if (i == tokens.size) return pos == s.length
            if (!dead.add(i to pos)) return false
            val t = tokens[i]
            return when {
                t == "*" -> (pos..s.length).any { visit(i + 1, it) }
                t == "?" -> pos < s.length && visit(i + 1, s.offsetByCodePoints(pos, 1))
                t.startsWith('{') -> {
                    val key = t.drop(1).dropLast(1)
                    var end = pos
                    val limit = if (key == "N") s.length else minOf(s.length, pos + key.length)
                    while (end < limit && s[end] in '0'..'9') end++
                    val min = if (key == "N") pos + 1 else pos + key.length
                    (end downTo min).any {
                        values[key] = s.substring(pos, it)
                        visit(i + 1, it)
                    }
                }
                else -> s.startsWith(t, pos, ignoreCase = true) && visit(i + 1, pos + t.length)
            }
        }
        if (!visit(0, 0)) return miss
        return readDate(values)?.let { NameMatch(it) } ?: NameMatch(null, NameError.INVALID)
    }
}

class FilenameRecognizer(private val options: NamingOptions) {
    private val rules = if (!options.custom) emptyList() else options.rules.filter { it.enabled }.map {
        it.title to requireNotNull(FilenamePattern.compile(it.pattern))
    }

    fun match(name: String): NameMatch {
        val miss = NameMatch(null, NameError.UNMATCHED)
        if (!name.isMp4Name()) return miss
        if (options.custom) {
            var invalid = false
            for ((title, pattern) in rules) {
                val result = pattern.match(name)
                if (result.parsed != null) return result.copy(rule = title)
                if (result.error == NameError.INVALID) invalid = true
            }
            return if (invalid) NameMatch(null, NameError.INVALID) else miss
        }
        VideoNameParser.parse(name)?.let { return NameMatch(it) }
        val stem = name.dropLast(4)
        // Match a whole day-first date before its year can absorb the following clock.
        val dates = date.findAll(stem).toList()
        if (dates.isEmpty()) return miss
        val candidates = dates.map { hit ->
            val g = hit.groupValues
            if (g[1].isNotEmpty()) listOf(g[1], g[3], g[4])
            else {
                val first = g[5].toInt()
                val second = g[7].toInt()
                if (first in 1..12 && second in 1..12 && first != second)
                    return NameMatch(null, NameError.AMBIGUOUS)
                if (second > 12) listOf(g[8], g[5], g[7]) else listOf(g[8], g[7], g[5])
            }
        }
        if (candidates.distinct().size > 1) return NameMatch(null, NameError.AMBIGUOUS)
        val hit = dates.first()
        val (year, month, day) = candidates.first()
        val fields = mutableMapOf("YYYY" to year, "MM" to month, "DD" to day)
        val rest = stem.substring(hit.range.last + 1)
        val clock = time.find(rest)
        if (clock != null) {
            listOf("HH", "mm", "ss", "SSS").forEachIndexed { i, field ->
                clock.groups[i + 1]?.let { fields[field] = it.value }
            }
            sequence.find(rest.substring(clock.value.length))?.let { fields["N"] = it.groupValues[1] }
        }
        return readDate(fields)?.let { NameMatch(it) } ?: NameMatch(null, NameError.INVALID)
    }

    fun resolve(match: NameMatch, modifiedMs: Long, metadata: () -> LocalDateTime?): ParsedVideoName? {
        val parsed = match.parsed
        if (parsed?.hasTime == true || match.error == NameError.AMBIGUOUS || match.error == NameError.INVALID)
            return parsed
        val embedded = if (options.useEmbedded) metadata() else null
        if (parsed != null) return if (embedded == null) parsed else
            parsed.copy(dateTime = parsed.date.atTime(embedded.toLocalTime()), hasTime = true)
        val dt = embedded ?: if (options.useModified && modifiedMs > 0)
            Instant.ofEpochMilli(modifiedMs).atZone(ZoneId.systemDefault()).toLocalDateTime() else return null
        return ParsedVideoName(dt.toLocalDate(), dt, Int.MAX_VALUE, false,
            source = if (embedded != null) DateSource.EMBEDDED else DateSource.MODIFIED)
    }

    companion object {
        private val date = Regex(
            """(?<![0-9])(?:((?:19|20)[0-9]{2})([_. -]?)([0-9]{2})\2([0-9]{2})""" +
                """|([0-9]{2})([_. -])([0-9]{2})\6((?:19|20)[0-9]{2}))""" +
                """(?=$|[^0-9]|[0-9]{6}(?:[0-9]{3})?(?![0-9]))"""
        )
        private val time = Regex("""^[T_. -]?([0-9]{2})[.:_ -]?([0-9]{2})[.:_ -]?([0-9]{2})(?:[.]?([0-9]{3}))?(?![0-9])""")
        private val sequence = Regex("""^[_-](?:00_)?([0-9]+)$""")
    }
}
