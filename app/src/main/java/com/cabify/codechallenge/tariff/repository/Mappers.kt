package com.cabify.codechallenge.tariff.repository

import com.cabify.codechallenge.tariff.model.PriceConfiguration
import com.cabify.codechallenge.tariff.repository.model.DiskPriceConfigurationDto
import com.cabify.codechallenge.tariff.repository.model.RemotePriceConfigurationDto

const val DefaultPricePerLuggage = 5.0

fun DiskPriceConfigurationDto.mapToDomain(): PriceConfiguration {
    return PriceConfiguration(
        pricePerKm = this.pricePerKm,
        pricePerSecond = this.pricePerSecond,
        pricePerLuggage = this.pricePerLuggage ?: DefaultPricePerLuggage
    )
}

fun RemotePriceConfigurationDto.mapToDisk(): DiskPriceConfigurationDto {
    return DiskPriceConfigurationDto(
        pricePerKm = this.pricePerKm,
        pricePerSecond = this.pricePerSecond,
        pricePerLuggage = this.pricePerLuggage,
    )
}

fun RemotePriceConfigurationDto.mapToDomain(): PriceConfiguration {
    return PriceConfiguration(
        pricePerKm = this.pricePerKm,
        pricePerSecond = this.pricePerSecond,
        pricePerLuggage = this.pricePerLuggage ?: DefaultPricePerLuggage
    )
}