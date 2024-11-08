package com.cabify.codechallenge.tariff

import com.cabify.codechallenge.location.LocationPoint
import com.cabify.codechallenge.tariff.model.PriceConfiguration
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class TariffCalculator {

    private var priceConfiguration: PriceConfiguration? = null

    fun calculateTicketPrice(
        routePassed: List<LocationPoint>,
        luggageUnits: Int = 0
    ): Double {
        val priceOfdistance = routePassed.calculateDistanceInZone(priceConfiguration!!.pricePerKm)
        val priceOfLuggages = luggageUnits.pricePerLuggage(5.0)
        return priceOfdistance + priceOfLuggages
    }

    fun getTariffs() {
        GlobalScope.launch {
            priceConfiguration = PriceProvider().getPriceConfiguration()
        }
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