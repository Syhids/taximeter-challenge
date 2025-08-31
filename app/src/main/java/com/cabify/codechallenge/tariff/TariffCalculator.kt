package com.cabify.codechallenge.tariff

import android.location.Location
import com.cabify.codechallenge.location.LocationPoint
import com.cabify.codechallenge.tariff.repository.PriceConfigurationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

typealias Cents = Int
typealias Euros = Double
typealias Km = Double
typealias Meters = Float

private fun distanceToInMetersAndroid(start: LocationPoint, end: LocationPoint): Meters {
    val ret = FloatArray(1)
    Location.distanceBetween(start.lat, start.long, end.lat, end.long, ret)
    return ret[0]
}

class TariffCalculator(
    val priceConfigurationRepository: PriceConfigurationRepository,
    val distanceCalculatorInMeters: (LocationPoint, LocationPoint) -> Meters = ::distanceToInMetersAndroid
) {
    suspend fun calculateTicketPrice(
        routePassed: List<LocationPoint>,
        luggageUnits: Int = 0
    ): Cents = withContext(Dispatchers.Default) {
        val eurosPerKm: Euros = priceConfigurationRepository.load().pricePerKm
        val priceOfDistance: Cents = (routePassed.calculateDistanceKmInZone() * eurosPerKm * 100).toInt()
        val priceOfLuggages: Cents = (luggageUnits.pricePerLuggage(5.0) * 100).toInt()
        return@withContext priceOfDistance + priceOfLuggages
    }

    fun List<LocationPoint>.calculateDistanceKmInZone(): Km {
        val filteredList = this
        var distanceMeters: Meters = 0f
        for (i in 0 until filteredList.size - 1) {
            val start = filteredList[i]
            val end = filteredList[i + 1]
            distanceMeters += distanceCalculatorInMeters(start, end)
        }

        return distanceMeters / 1000.0 // convert to km
    }

    fun Int.pricePerLuggage(luggageUnitPrice: Euros): Euros {
        return this * luggageUnitPrice
    }
}