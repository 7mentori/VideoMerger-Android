package com.videomerger.tablet.media

import com.videomerger.tablet.model.DateSource
import com.videomerger.tablet.model.naturalOrder
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.*
import org.junit.Test

class FilenameRulesTest {
    private val auto = FilenameRecognizer(NamingOptions())
    private val expected = LocalDateTime.of(2026, 12, 28, 11, 42, 34)

    @Test fun autoFormats() {
        listOf("VID_20261228_114234_491.mp4", "VID_20261228_114234_00_491.MP4",
            "DJI_20261228_114234_5.mp4", "IMG_20261228114234.mp4", "20261228114234.mp4",
            "旅行_2026-12-28_11-42-34.mp4", "2026_12_28_11_42_34.mp4", "2026.12.28 11.42.34.mp4"
        ).forEach { assertEquals(it, expected, auto.match(it).parsed?.dateTime) }
        assertFalse(auto.match("旅行_2026.12.28.mp4").parsed!!.hasTime)
        assertEquals(123000000, auto.match("20261228114234123.mp4").parsed!!.dateTime.nano)
        assertEquals(491, auto.match("VID_20261228_114234_00_491.mp4").parsed!!.sequence)
    }

    @Test fun invalidDatesAndAmbiguityStayVisible() {
        assertEquals(expected, auto.match("Trip_28-12-2026_11-42-34_123.mp4").parsed?.dateTime)
        assertEquals(expected, auto.match("Trip_12-28-2026_11-42-34.mp4").parsed?.dateTime)
        assertEquals(NameError.AMBIGUOUS, auto.match("Trip_05-06-2026_11-42-34.mp4").error)
        for (bad in listOf("20260229.mp4", "IMG_20261302.mp4", "20261228_250000.mp4",
            "20261128_115960.mp4", "20261128_129000.mp4")) {
            assertEquals(bad, NameError.INVALID, auto.match(bad).error)
        }
        assertNotNull(auto.match("20240229.mp4").parsed)
        val conflict = auto.match("20261128_20261228.mp4")
        assertEquals(NameError.AMBIGUOUS, conflict.error)
        assertNull(auto.resolve(conflict, 5000) { error("ambiguous date") })
        assertNull(auto.match("12320261228.mp4").parsed)
        assertNull(auto.match("20261228.mov").parsed)
    }

    @Test fun fallbackIsLazyAndOptIn() {
        val missing = auto.match("GOPR0123.mp4")
        val dated = auto.match("20261228.mp4")
        assertEquals(expected, auto.resolve(auto.match("20261228_114234.mp4"), 42) { error("no read") }!!.dateTime)
        assertEquals(expected, auto.resolve(dated, 0) { expected.minusDays(1) }!!.dateTime)
        assertEquals(DateSource.EMBEDDED, auto.resolve(missing, 42) { expected }!!.source)
        assertNull(auto.resolve(missing, 42) { null })
        val custom = FilenameRecognizer(NamingOptions(custom = true))
        assertNull(custom.resolve(missing, 42) { error("custom default") })
        val modified = FilenameRecognizer(NamingOptions(embedded = false, modified = true))
        assertEquals(DateSource.MODIFIED, modified.resolve(missing, 5000) { error("disabled") }!!.source)
        assertNull(modified.resolve(missing, 0) { null })
    }

    @Test fun parseRecordingDateInLocalZone() {
        val zone = ZoneId.of("Asia/Taipei")
        assertEquals(expected, recordingDate("20261228T034234.000Z", zone))
        assertEquals(expected, recordingDate("2026-12-28T03:42:34Z", zone))
        assertEquals(expected.plusHours(12), recordingDate("20261228T154234Z", zone))
        assertNull(recordingDate("19040101T000000.000Z", zone))
        assertNull(recordingDate("", zone))
    }

    @Test fun customTokensEscapedAndValidated() {
        val format = FilenamePattern.compile("?[A]+*_{DD}-{MM}-{YY}_{HH}-{mm}-{ss}.{SSS}_{N}.mp4")!!
        val parsed = format.match("x[A]+abc_28-12-26_11-42-34.125_000345.Mp4").parsed!!
        assertEquals(expected.withNano(125000000), parsed.dateTime)
        assertEquals(345, parsed.sequence)
        assertNull(format.match("xA_28-12-26_11-42-34.125_000345.mp4").parsed)
        assertNull(format.match("x[A]+abc_31-02-26_11-42-34.125_000345.mp4").parsed)
        for (bad in listOf("", "{YY}{DD}", "{YYYY}{MM}{DD}{DD}", "{YYYY}{MM}{DD}{U}",
            "{YYYY}{MM}{DD}{HH}", "{YYYY}{MM}{DD}{SSS}", "{YYYY}{YY}{MM}{DD}", "{YYYY}{MM}{DD}{"))
            assertNull(bad, FilenamePattern.compile(bad))
    }

    @Test fun rulePriorityAndReport() {
        val a = NameRule("DMY", "*_{DD}-{MM}-{YYYY}")
        val b = NameRule("MDY", "*_{MM}-{DD}-{YYYY}")
        val fn = "Trip_04-05-2026.mp4"
        fun options(vararg r: NameRule) = FilenameRecognizer(NamingOptions(custom = true, rules = r.toList()))
        assertEquals(5, options(a, b).match(fn).parsed!!.date.monthValue)
        assertEquals(4, options(b, a).match(fn).parsed!!.date.monthValue)
        assertEquals("MDY", options(a.copy(enabled = false), b).match(fn).rule)
        val report = options(a).testNames(listOf(fn, fn, "Trip_31-02-2026.mp4", "20261228.mp4"))
        assertEquals(1, report.days)
        assertEquals(2, report.failures.size)
        assertEquals(NameError.INVALID, report.failures.first().second)
    }

    @Test fun sampleBuilderAndNaturalOrder() {
        for (name in listOf("VID_20261228_114234_491.mp4","VID_20261228_114234_00_491.mp4",
            "20261228114234.mp4", "Trip_28-12-2026_11-42-34.mp4", "2026.12.28 11.42.34.mp4")) {
            val generated = splitSample(name).joinToString("") { it.token }
            assertEquals(generated, expected, FilenamePattern.compile(generated)?.match(name)?.parsed?.dateTime)
        }
        assertTrue(naturalOrder("clip2.mp4", "Clip10.mp4") < 0)
        assertTrue(naturalOrder("clip00012.mp4", "clip3.mp4") > 0)
    }
}
