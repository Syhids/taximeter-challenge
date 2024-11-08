package com.cabify.codechallenge.tariff.model

import com.google.gson.annotations.SerializedName

data class PriceConfiguration(
    // The price per km is calculated with the distance between the origin and the destination.
    @SerializedName("price_per_km")
    val pricePerKm: Double,
    // Every seconds is passed has to by multiplied by the price per second.
    @SerializedName("price_per_second")
    val pricePerSecond: Double,
)