package com.videomerger.tablet.media

import com.videomerger.tablet.model.isMp4Name

internal data class NamePart(val text: String, val token: String)

internal fun splitSample(filename: String): List<NamePart> {
    val stem = if (filename.isMp4Name()) filename.dropLast(4) else filename
    val parts = mutableListOf<NamePart>()
    val used = mutableSetOf<String>()
    fun add(value: String, token: String) {
        parts += NamePart(value, token)
        used += token
    }
    for (match in Regex("""[0-9]+|[\p{L}]+|[^0-9\p{L}]+""").findAll(stem)) {
        var text = match.value
        fun emit(key: String) {
            add(text.take(key.length), "{$key}")
            text = text.drop(key.length)
        }
        if (text.first() !in '0'..'9') {
            add(text, if (text.first().isLetter()) "*" else text)
            continue
        }
        if ("{YYYY}" !in used && text.length in listOf(8, 14, 17)) {
            if (text.take(4).toInt() in 1900..2099) {
                emit("YYYY"); emit("MM"); emit("DD")
            } else {
                emit("DD"); emit("MM"); emit("YYYY")
            }
        }
        if ("{HH}" !in used && text.length in listOf(6, 9)) {
            emit("HH"); emit("mm"); emit("ss")
            if (text.isNotEmpty()) emit("SSS")
        }
        if (text.isEmpty()) continue
        val token = when {
            "{YYYY}" !in used && text.length == 4 -> "{YYYY}"
            text.length == 2 && "{YYYY}" !in used && "{DD}" !in used -> "{DD}"
            text.length == 2 && "{MM}" !in used -> "{MM}"
            text.length == 2 && "{DD}" !in used -> "{DD}"
            text.length == 2 && "{HH}" !in used -> "{HH}"
            text.length == 2 && "{mm}" !in used -> "{mm}"
            text.length == 2 && "{ss}" !in used -> "{ss}"
            text == "00" && match.range.last < stem.lastIndex -> text
            "{N}" !in used -> "{N}"
            else -> text
        }
        add(text, token)
    }
    return parts
}

internal data class FilenameTest(val total: Int, val days: Int, val failures: List<Pair<String, NameError>>)

internal fun FilenameRecognizer.testNames(names: List<String>): FilenameTest {
    val failed = mutableListOf<Pair<String, NameError>>()
    val dates = mutableSetOf<java.time.LocalDate>()
    for (name in names) {
        val result = match(name)
        if (result.parsed == null) failed += name to (result.error ?: NameError.UNMATCHED)
        else dates += result.parsed.date
    }
    return FilenameTest(names.size, dates.size, failed)
}
