package com.cabify.codechallenge.tariff

import android.location.Location
import com.cabify.codechallenge.location.LocationPoint
import com.cabify.codechallenge.tariff.model.PriceConfiguration
import com.cabify.codechallenge.tariff.repository.DefaultPricePerLuggage
import com.cabify.codechallenge.tariff.repository.PriceConfigurationRepository
import com.cabify.codechallenge.taximeter.TaximeterViewModel.SupplementType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

typealias Cents = Int // If any user is willing to overflow this (21M), they deserve it.
typealias Euros = Double
typealias Km = Double
typealias Meters = Float
typealias Seconds = Int // We have max ~68 years. Enough!
typealias SupplementUnitsCount = Int

private fun distanceToInMetersAndroid(start: LocationPoint, end: LocationPoint): Meters {
    val ret = FloatArray(1)
    Location.distanceBetween(start.lat, start.long, end.lat, end.long, ret)
    return ret[0]
}

class TariffCalculator(
    val priceConfigurationRepository: PriceConfigurationRepository,
    val distanceCalculatorInMeters: (LocationPoint, LocationPoint) -> Meters = ::distanceToInMetersAndroid,
    val supplementPriceProvider: SupplementPriceProvider,
) {
    companion object {
        val defaultPriceConfiguration = PriceConfiguration(
            pricePerKm = 0.1,
            pricePerSecond = 0.027,
            pricePerLuggage = DefaultPricePerLuggage,
        )
    }

    sealed class Result {
        data class Success(val tariffResult: TariffResult) : Result()
        //TODO: To be implemented in future versions
        //data object ConfigurationError : Result()
    }

    data class TariffResult(
        val totalPriceCents: Cents,
        val distanceKm: Km,
        val totalTimeSeconds: Seconds,
        val priceOfDistanceCents: Cents,
        val pricePerTotalTimeCents: Cents,
        val pricesPerSupplement: Map<SupplementType, Cents>,
    ) {
        val supplementsTotalPrice: Cents get() = pricesPerSupplement.values.sum()
    }

    suspend fun calculateTicketPrice(
        routePassed: List<LocationPoint>,
        supplements: Map<SupplementType, SupplementUnitsCount>,
    ): Result = withContext(Dispatchers.Default) {
        // Maybe the price configuration could be better inside the supplement price provider
        val priceConfigurationResult = priceConfigurationRepository.load()

        return@withContext when (priceConfigurationResult) {
            is PriceConfigurationRepository.Result.Success -> Result.Success(
                buildTariffResult(routePassed, supplements, priceConfigurationResult.priceConfiguration)
            )

            //TODO: If remote fails, at least we should show feedback to the user
            is PriceConfigurationRepository.Result.RemoteFailed -> Result.Success(
                buildTariffResult(routePassed, supplements, defaultPriceConfiguration)
            )
        }
    }

    private fun buildTariffResult(
        routePassed: List<LocationPoint>,
        supplements: Map<SupplementType, SupplementUnitsCount>,
        priceConfiguration: PriceConfiguration,
    ): TariffResult {
        val eurosPerKm: Euros = priceConfiguration.pricePerKm
        val eurosPerSecond: Euros = priceConfiguration.pricePerSecond
        val distanceKm = routePassed.calculateDistanceInZoneKm()
        val totalTimeSeconds = routePassed.calculateTotalTimeSeconds()
        val priceOfDistance: Cents = (distanceKm * eurosPerKm * 100).toInt()
        val pricePerTotalTime: Cents = (totalTimeSeconds * eurosPerSecond * 100).toInt()
        val pricesPerSupplement: Map<SupplementType, Cents> = supplements.map { (type, count) ->
            type to supplementPriceProvider.getPricePerUnitInCents(priceConfiguration, type) * count
        }.toMap()
        val totalSupplementsPrice: Cents = pricesPerSupplement.values.sum()

        return TariffResult(
            priceOfDistanceCents = priceOfDistance,
            pricePerTotalTimeCents = pricePerTotalTime,
            pricesPerSupplement = pricesPerSupplement,
            totalPriceCents = priceOfDistance + pricePerTotalTime + totalSupplementsPrice,
            distanceKm = distanceKm,
            totalTimeSeconds = totalTimeSeconds,
        )
    }

    fun List<LocationPoint>.calculateTotalTimeSeconds(): Seconds {
        if (this.size < 2) return 0
        val start = this.first()
        val end = this.last()
        return ((end.timestamp - start.timestamp) / 1000).toInt() // convert to seconds
    }

    fun List<LocationPoint>.calculateDistanceInZoneKm(): Km {
        val filteredList = this
        var distanceMeters: Meters = 0f
        for (i in 0 until filteredList.size - 1) {
            val start = filteredList[i]
            val end = filteredList[i + 1]
            distanceMeters += distanceCalculatorInMeters(start, end)
        }

        return distanceMeters / 1000.0 // convert to km
    }
}