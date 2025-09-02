package com.cabify.codechallenge.tariff.model

data class PriceConfiguration(
    val pricePerKm: Double,
    val pricePerSecond: Double,
    val pricePerLuggage: Double,
)