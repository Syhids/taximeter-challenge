package com.cabify.codechallenge.tariff.repository.model

data class DiskPriceConfigurationDto(
    val pricePerKm: Double,
    val pricePerSecond: Double,
    val pricePerLuggage: Double?,
)