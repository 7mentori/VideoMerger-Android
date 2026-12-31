package com.videomerger.tablet

import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class TranslationTest {
    private val res = File("src/main/res")
    private val languages = mapOf(
        "en" to "values", "ja" to "values-ja",
        "zh-Hans" to "values-b+zh+Hans", "zh-Hant" to "values-b+zh+Hant"
    )

    private fun readStrings(folder: String): Map<String, String> {
        val xml = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(File(res, "$folder/strings.xml"))
        val nodes = xml.getElementsByTagName("string")
        val strings = mutableMapOf<String, String>()
        for (index in 0 until nodes.length) {
            val node = nodes.item(index) as Element
            val key = node.getAttribute("name")
            val value = node.textContent.removeSurrounding("\"")
            assertTrue("$folder/$key", value.isNotBlank() && key !in strings)
            strings[key] = value
        }
        return strings
    }

    @Test fun everyLanguageHasAllStringsAndMatchingArguments() {
        val base = readStrings("values")
        val placeholder = Regex("%[0-9]+[$]s")
        fun arguments(value: String) = placeholder.findAll(value).map { it.value }.sorted().toList()
        for ((tag, folder) in languages) {
            val strings = readStrings(folder)
            assertEquals(tag, base.keys, strings.keys)
            for ((key, value) in strings) {
                val args = arguments(base.getValue(key))
                assertEquals("$tag/$key", args, arguments(value))
                if (args.isNotEmpty()) {
                    val samples = Array(args.size) { "test$it" }
                    val rendered = String.format(Locale.forLanguageTag(tag), value, *samples)
                    assertTrue("$tag/$key", samples.all { it in rendered })
                }
            }
        }
    }

    @Test fun androidLanguageSettingsMatchTranslations() {
        val xml = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(File(res, "xml/locales_config.xml"))
        val nodes = xml.getElementsByTagName("locale")
        val tags = (0 until nodes.length).map { (nodes.item(it) as Element).getAttribute("android:name") }
        assertEquals(languages.keys, tags.toSet())
    }
}
