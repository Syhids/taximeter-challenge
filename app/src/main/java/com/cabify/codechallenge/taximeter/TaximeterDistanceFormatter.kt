package com.cabify.codechallenge.taximeter

import java.util.Locale

class TaximeterDistanceFormatter(
    val localeProvider: () -> Locale = { Locale.getDefault() }
) {
    fun format(distanceKm: Double): String {
        return when {
            distanceKm <= 0.0 -> "-"
            distanceKm < 1.0 -> String.format(localeProvider(), "%.0f m", distanceKm * 1000.0)
            else -> String.format(localeProvider(), "%.1f km", distanceKm)
        }
    }
}