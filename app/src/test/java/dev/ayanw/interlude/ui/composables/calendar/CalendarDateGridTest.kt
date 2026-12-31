package dev.ayanw.interlude.ui.composables.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarDateGridTest {
    @Test
    fun tintAlphaDistinguishesHighEntryCounts() {
        val scale = 22
        val alpha7 = dateCellTintAlpha(7, scale)
        val alpha8 = dateCellTintAlpha(8, scale)
        val alpha15 = dateCellTintAlpha(15, scale)
        val alpha22 = dateCellTintAlpha(22, scale)

        assertTrue(alpha7 < alpha15)
        assertTrue(alpha22 - alpha7 >= 0.2f)
        assertTrue(alpha8 < alpha15)
        assertTrue(alpha15 < alpha22)
        assertEquals(0f, dateCellTintAlpha(0, scale), 0.0001f)
        assertEquals(0.6f, alpha22, 0.0001f)
    }
}
