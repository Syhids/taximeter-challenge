package com.cabify.codechallenge.taximeter

import java.util.Locale

class TaximeterTimeFormatter(
    // For testing, just in case locale alters behavior
    val localeProvider: () -> Locale = { Locale.getDefault() }
) {
    enum class TimeFormat {
        Short, Detailed
    }

    fun format(seconds: Int, timeFormat: TimeFormat): String =
        when (timeFormat) {
            TimeFormat.Short -> shortTimeFormatter(seconds)
            TimeFormat.Detailed -> fullTimeFormatter(seconds)
        }

    private val shortTimeFormatter: (timeSeconds: Int) -> String = { timeSeconds ->
        var minutesPart = timeSeconds / 60
        val secondsPart = timeSeconds % 60
        val hoursPart = minutesPart / 60

        when {
            timeSeconds == 0 -> "-"
            timeSeconds < 60 -> String.format(localeProvider(), "%ds", secondsPart)
            hoursPart > 0 -> String.format(localeProvider(), "%dh %dm", hoursPart, minutesPart % 60)
            else -> String.format(localeProvider(), "%dm %ds", minutesPart, secondsPart)
        }
    }
    private val fullTimeFormatter: (timeSeconds: Int) -> String = { timeSeconds ->
        val minutesPart = timeSeconds / 60
        val secondsPart = timeSeconds % 60
        val hoursPart = minutesPart / 60

        if (hoursPart > 0)
            String.format(localeProvider(), "%dh %dm %ds", hoursPart, minutesPart % 60, secondsPart)
        else
            String.format(localeProvider(), "%dm %ds", minutesPart, secondsPart)
    }
}