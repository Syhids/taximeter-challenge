package com.cabify.codechallenge.taximeter

import com.cabify.codechallenge.taximeter.TaximeterTimeFormatter.TimeFormat
import org.junit.Assert.*
import org.junit.Test
import java.util.Locale

/**
 * These tests are based on requirements *supposedly* provided by UX
 */
class TaximeterTimeFormatterTest {
    private fun givenSut(): TaximeterTimeFormatter {
        return TaximeterTimeFormatter(localeProvider = { Locale("es", "ES") })
    }

    infix fun Pair<Int, String>.comment(comment: String) = Triple(this.first, this.second, comment)

    @Test
    fun testABunchOfCasesInShortFormat() {
        val formatter = givenSut()
        // Given (time in seconds), expected, comment
        val dataShort = listOf(
            0 to "-" comment "Zero special case",
            1 to "1s" comment "Only seconds if less than 1 minute",
            10 to "10s" comment "",
            60 to "1m 0s" comment "Seconds should be shown if less than 1 hour",
            61 to "1m 1s" comment "",
            120 to "2m 0s" comment "",
            1 * 60 * 60 to "1h 0m" comment "Seconds should be skipped if more than 1 hour",
            1 * 60 * 60 + 30 to "1h 0m" comment "",
            1 * 60 * 60 + 2 * 60 + 30 to "1h 2m" comment "",
            2 * 60 * 60 + 2 * 60 + 30 to "2h 2m" comment "",
        )

        dataShort.forEach { (given, expected, comment) ->
            val result = formatter.format(given, TimeFormat.Short)
            assertEquals("Short format for $given seconds. $comment", expected, result)
        }
    }

    @Test
    fun testABunchOfCasesInDetailedFormat() {
        // Given (time in seconds), expected, comment
        val dataDetailed = listOf(
            0 to "0m 0s" comment "Zero special case in detailed format",
            1 to "0m 1s" comment "Minutes should appear even if 0",
            10 to "0m 10s" comment "",
            60 to "1m 0s" comment "",
            61 to "1m 1s" comment "",
            120 to "2m 0s" comment "",
            1 * 60 * 60 to "1h 0m 0s" comment "Minutes and seconds should appear even if 0, when more than 1 hour",
            1 * 60 * 60 + 30 to "1h 0m 30s" comment "Minutes should appear even if 0, when more than 1 hour",
            1 * 60 * 60 + 2 * 60 + 30 to "1h 2m 30s" comment "",
            2 * 60 * 60 + 2 * 60 + 30 to "2h 2m 30s" comment "",
        )
        val formatter = givenSut()

        dataDetailed.forEach { (given, expected, comment) ->
            val result = formatter.format(given, TimeFormat.Detailed)
            assertEquals("Detailed format for $given seconds. $comment", expected, result)
        }
    }
}