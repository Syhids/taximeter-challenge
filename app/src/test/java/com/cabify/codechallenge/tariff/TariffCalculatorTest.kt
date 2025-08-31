package com.cabify.codechallenge.tariff

import com.cabify.codechallenge.location.LocationPoint
import com.cabify.codechallenge.tariff.model.PriceConfiguration
import com.cabify.codechallenge.tariff.repository.PriceConfigurationDataSource
import com.cabify.codechallenge.tariff.repository.PriceConfigurationRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TariffCalculatorTest {
    class StubPriceConfigurationDataSource(val value: Result<PriceConfiguration>) :
        PriceConfigurationDataSource {
        override suspend fun load(): Result<PriceConfiguration> {
            return value
        }
    }

    private fun givenApiReturns(pricePerKm: Double = 0.0, pricePerSecond: Double = 0.0) =
        StubPriceConfigurationDataSource(
            Result.success(
                PriceConfiguration(
                    pricePerKm = pricePerKm,
                    pricePerSecond = pricePerSecond,
                )
            )
        )

    private fun createSut(
        remoteDataSource: PriceConfigurationDataSource,
        distanceCalculatorInMeters: (LocationPoint, LocationPoint) -> Meters
    ): TariffCalculator {
        val repo = PriceConfigurationRepository(remoteDataSource)
        return TariffCalculator(repo, distanceCalculatorInMeters = distanceCalculatorInMeters)
    }

    fun createRoutePoint(lat: Double, lon: Double, timestamp: Long = 0L) = LocationPoint(
        lat = lat,
        long = lon,
        zone = "",
        timestamp = timestamp
    )

    @Test
    fun givenValidPricePerKm_whenCalculatingTariff_shouldReturnCorrectly() = runTest {
        // Faked, we don't want to test the Android implementation, and this test runs on the JVM
        val alwaysOneKmPerRouteSegmentDistanceCalculator = { p1: LocationPoint, p2: LocationPoint -> 1000.0f }
        val routeWith2Km = listOf(
            createRoutePoint(0.0, 0.0),
            createRoutePoint(0.0, 1.0),
            createRoutePoint(0.0, 2.0),
        )
        val remoteDataSource = givenApiReturns(pricePerKm = 0.1)
        val sut = createSut(remoteDataSource, alwaysOneKmPerRouteSegmentDistanceCalculator)

        val tariffCents = sut.calculateTicketPrice(routeWith2Km, luggageUnits = 0)

        assertEquals(20, tariffCents)
    }
}