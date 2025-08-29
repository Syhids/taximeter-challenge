package com.cabify.codechallenge.tariff.model

import android.annotation.SuppressLint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError") // Using internal API, but this API is stable as of Kotlin 2.x
@Serializable
data class PriceConfiguration(
    // The price per km is calculated with the distance between the origin and the destination.
    @SerialName("price_per_km")
    val pricePerKm: Double,
    // Every seconds is passed has to by multiplied by the price per second.
    @SerialName("price_per_second")
    val pricePerSecond: Double,
)