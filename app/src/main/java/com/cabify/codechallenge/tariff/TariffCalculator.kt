package com.cabify.codechallenge.tariff

import com.cabify.codechallenge.location.LocationPoint
import com.cabify.codechallenge.tariff.repository.PriceConfigurationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

typealias Cents = Int
typealias Euros = Double

class TariffCalculator(
    val priceConfigurationRepository: PriceConfigurationRepository = PriceConfigurationRepository(),
) {
    suspend fun calculateTicketPrice(
        routePassed: List<LocationPoint>,
        luggageUnits: Int = 0
    ): Cents = withContext(Dispatchers.Default) {
        val eurosPerKm: Euros = priceConfigurationRepository.load().pricePerKm
        val priceOfDistance: Cents = (routePassed.calculateDistanceInZone() * eurosPerKm * 100).toInt()
        val priceOfLuggages: Cents = (luggageUnits.pricePerLuggage(5.0) * 100).toInt()
        return@withContext priceOfDistance + priceOfLuggages
    }

    fun loadTariffsAsync() {
        priceConfigurationRepository.loadAsync()
    }

    @Deprecated("Use loadTariffsAsync instead", ReplaceWith("loadTariffsAsync()"))
    fun getTariffs() {
        loadTariffsAsync()
    }
}

typealias Km = Double
fun List<LocationPoint>.calculateDistanceInZone(): Km {
    val filteredList = this
    var distance = 0.0
    for (i in 0 until filteredList.size - 1) {
        val start = filteredList[i]
        val end = filteredList[i + 1]
        distance += start.distanceToInKm(end)
    }
    return distance
}

fun LocationPoint.distanceToInKm(locationPointEnd: LocationPoint): Double {
    // todo calculate distance in km from one point to the other
    return 1.0
}

fun Int.pricePerLuggage(luggageUnitPrice: Euros): Euros {
    return this * luggageUnitPrice
}