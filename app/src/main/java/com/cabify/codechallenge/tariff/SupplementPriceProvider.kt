package com.cabify.codechallenge.tariff

import com.cabify.codechallenge.tariff.model.PriceConfiguration
import com.cabify.codechallenge.taximeter.TaximeterViewModel.SupplementType

interface SupplementPriceProvider {
    fun getPricePerUnitInCents(configuration: PriceConfiguration, supplementType: SupplementType): Int
}

/**
 * Meant to be easily extended if a new supplement is added.
 */
class RealSupplementPriceProvider : SupplementPriceProvider {
    override fun getPricePerUnitInCents(configuration: PriceConfiguration, supplementType: SupplementType): Int =
        when (supplementType) {
            SupplementType.Luggage -> (configuration.pricePerLuggage * 100).toInt()
        }
}