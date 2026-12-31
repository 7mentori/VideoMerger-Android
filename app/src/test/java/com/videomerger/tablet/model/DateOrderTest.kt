package com.videomerger.tablet.model

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class DateOrderTest {
    private fun day(date: String) = DailyGroup(
        LocalDate.parse(date), emptyList(), emptyList(),
        hasIneligibleFiles = false, alreadyOutput = false, defaultSelected = false
    )

    @Test fun switchingDirectionPreservesGroupsAndSourceOrder() {
        val oldest = day("2026-11-07")
        val middle = day("2026-12-28")
        val newest = day("2027-01-01")
        val source = listOf(middle, oldest, newest)
        val order = DateOrder.NEWEST_FIRST
        val displayed = order.arrange(source)
        assertEquals(listOf(newest, middle, oldest), displayed)
        assertSame(newest, displayed.first())
        assertEquals(listOf(oldest, middle, newest), order.reversed().arrange(source))
        assertEquals(order, order.reversed().reversed())
        assertEquals(listOf(middle, oldest, newest), source)
    }

    @Test fun emptyAndSingleDayListsAreStable() {
        val one = listOf(day("2026-12-28"))
        for (order in DateOrder.entries) {
            assertEquals(emptyList<DailyGroup>(), order.arrange(emptyList()))
            assertEquals(one, order.arrange(one))
        }
    }
}
