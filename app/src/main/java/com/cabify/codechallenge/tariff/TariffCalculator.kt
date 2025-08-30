package com.cabify.codechallenge.tariff

import com.cabify.codechallenge.location.LocationPoint
import com.cabify.codechallenge.tariff.repository.PriceConfigurationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

class TariffCalculator(
    val priceConfigurationRepository: PriceConfigurationRepository = PriceConfigurationRepository(),
) {
    @Deprecated("Blocking call! Use calculateTicketPrice instead", ReplaceWith("calculateTicketPrice(routePassed, luggageUnits)"))
    fun calculateTicketPriceSync(
        routePassed: List<LocationPoint>,
        luggageUnits: Int = 0,
    ): Double {
        return runBlocking {
            calculateTicketPrice(routePassed, luggageUnits)
        }
    }

    suspend fun calculateTicketPrice(
        routePassed: List<LocationPoint>,
        luggageUnits: Int = 0
    ): Double = withContext(Dispatchers.Default) {
        val pricePerKm = priceConfigurationRepository.load().pricePerKm
        val priceOfdistance = routePassed.calculateDistanceInZone(pricePerKm)
        val priceOfLuggages = luggageUnits.pricePerLuggage(5.0)
        return@withContext priceOfdistance + priceOfLuggages
    }

    fun loadTariffsAsync() {
        priceConfigurationRepository.loadAsync()
    }

    @Deprecated("Use loadTariffsAsync instead", ReplaceWith("loadTariffsAsync()"))
    fun getTariffs() {
        loadTariffsAsync()
    }
}

fun List<LocationPoint>.calculateDistanceInZone(pricePerKm: Double): Double {
    val filteredList = this
    var distance = 0.0
    for (i in 0 until filteredList.size - 1) {
        val start = filteredList[i]
        val end = filteredList[i + 1]
        distance += start.distanceToInKm(end)
    }
    return distance * pricePerKm
}

fun LocationPoint.distanceToInKm(locationPointEnd: LocationPoint): Double {
    // todo calculate distance in km from one point to the other
    return 1.0
}

fun Int.pricePerLuggage(luggageUnitPrice: Double): Double {
    return this * luggageUnitPrice
}