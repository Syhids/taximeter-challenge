package com.cabify.codechallenge.taximeter

import org.junit.Assert.*
import org.junit.Test
import java.util.Locale

/**
 * These tests are based on requirements *supposedly* provided by UX
 */
class TaximeterDistanceFormatterTest {
    @Test
    fun testZeroSpecialCase() {
        val formatter = TaximeterDistanceFormatter({ Locale("es", "ES") })

        assertEquals("-", formatter.format(0.0))
    }

    @Test
    fun givenFormatter_whenPassingLessThan1Km_thenShouldShowMeters() {
        val formatter = TaximeterDistanceFormatter({ Locale("es", "ES") })

        assertEquals("500 m", formatter.format(0.5))
    }

    @Test
    fun givenFormatter_whenPassingMoreThan1Km_thenShouldShowKmAndMetersWith1DecimalRounded() {
        val formatter = TaximeterDistanceFormatter({ Locale("es", "ES") })

        assertEquals("1,0 km", formatter.format(1.0))
        assertEquals("1,5 km", formatter.format(1.5))
        assertEquals("1,6 km", formatter.format(1.55))
    }
}