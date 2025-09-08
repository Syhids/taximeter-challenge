package com.cabify.codechallenge.tariff

import com.cabify.codechallenge.location.LocationPoint
import com.cabify.codechallenge.tariff.repository.DefaultPricePerLuggage
import com.cabify.codechallenge.tariff.repository.DiskPriceConfigurationDataSource
import com.cabify.codechallenge.tariff.repository.model.DiskPriceConfigurationDto
import com.cabify.codechallenge.tariff.repository.RemotePriceConfigurationDataSource
import com.cabify.codechallenge.tariff.repository.PriceConfigurationRepository
import com.cabify.codechallenge.tariff.repository.model.RemotePriceConfigurationDto
import com.cabify.codechallenge.taximeter.TaximeterViewModel.SupplementType
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.collections.buildMap
import kotlin.collections.set

class TariffCalculatorTest {
    class StubRemotePriceConfigurationDataSource(val value: Result<RemotePriceConfigurationDto>) :
        RemotePriceConfigurationDataSource {
        override suspend fun load(): Result<RemotePriceConfigurationDto> {
            return value
        }
    }

    private fun givenApiReturns(
        pricePerKm: Double = 0.0,
        pricePerSecond: Double = 0.0,
        pricePerLuggage: Double = DefaultPricePerLuggage,
    ) =
        StubRemotePriceConfigurationDataSource(
            Result.success(
                RemotePriceConfigurationDto(
                    pricePerKm = pricePerKm,
                    pricePerSecond = pricePerSecond,
                    pricePerLuggage = pricePerLuggage,
                )
            )
        )

    class DummyDiskPriceConfigurationDataSource : DiskPriceConfigurationDataSource {
        override suspend fun load(): DiskPriceConfigurationDataSource.DiskResult =
            DiskPriceConfigurationDataSource.DiskResult.NotValid()

        override suspend fun save(obj: DiskPriceConfigurationDto) {}

        override suspend fun clear() {}
    }

    private fun createSut(
        remoteDataSource: RemotePriceConfigurationDataSource,
        distanceCalculatorInMeters: (LocationPoint, LocationPoint) -> Meters
    ): TariffCalculator {
        val repo = PriceConfigurationRepository(remoteDataSource, DummyDiskPriceConfigurationDataSource())
        return TariffCalculator(repo,
            distanceCalculatorInMeters = distanceCalculatorInMeters,
            supplementPriceProvider = RealSupplementPriceProvider(),
        )
    }

    fun createRoutePoint(lat: Double = 0.0, lon: Double = 0.0, timestamp: Long = 0L) = LocationPoint(
        lat = lat,
        long = lon,
        zone = "",
        timestamp = timestamp
    )

    private val noDistanceCalculation = { p1: LocationPoint, p2: LocationPoint -> 0.0f }
    private val noSupplements = emptyMap<SupplementType, SupplementUnitsCount>()

    @Test
    fun givenValidPricePerKm_whenCalculatingTariff_shouldReturnCorrectly() = runTest {
        // Distance calculation is stubbed, we don't want to test the Android implementation, and this test runs on the JVM
        val alwaysOneKmPerRouteSegmentDistanceCalculator = { p1: LocationPoint, p2: LocationPoint -> 1000.0f }
        val routeWith2Km = listOf(
            createRoutePoint(0.0, 0.0),
            createRoutePoint(0.0, 1.0),
            createRoutePoint(0.0, 2.0),
        )
        val remoteDataSource = givenApiReturns(pricePerKm = 0.1)
        val sut = createSut(remoteDataSource, alwaysOneKmPerRouteSegmentDistanceCalculator)

        val tariffCents = (sut.calculateTicketPrice(
            routeWith2Km,
            noSupplements,
        ) as TariffCalculator.Result.Success).tariffResult.totalPriceCents

        assertEquals(20, tariffCents)
    }

    @Test
    fun givenValidPricePerSecond_whenCalculatingTariff_shouldReturnCorrectly() = runTest {
        val routeOf50Seconds = listOf(
            createRoutePoint(timestamp = 0L),
            createRoutePoint(timestamp = 6_000L),
            createRoutePoint(timestamp = 50_000L),
        )
        val remoteDataSource = givenApiReturns(pricePerSecond = 0.02)
        val sut = createSut(remoteDataSource, noDistanceCalculation)

        val tariffCents = (sut.calculateTicketPrice(
            routeOf50Seconds,
            noSupplements,
        ) as TariffCalculator.Result.Success).tariffResult.totalPriceCents

        assertEquals(100, tariffCents)
    }

    @Test
    fun givenValidPricePerLuggage_whenCalculatingTariff_shouldReturnCorrectly() = runTest {
        val anyValidRoute = listOf(
            createRoutePoint(timestamp = 0L),
            createRoutePoint(timestamp = 1_000L),
        )
        val remoteDataSource = givenApiReturns(pricePerSecond = 0.0, pricePerKm = 0.0, pricePerLuggage = 10.0)
        val sut = createSut(remoteDataSource, noDistanceCalculation)

        val tariffResult = (sut.calculateTicketPrice(
            anyValidRoute,
            buildMap { this[SupplementType.Luggage] = 1 },
        ) as TariffCalculator.Result.Success).tariffResult

        assertEquals(10_00, tariffResult.totalPriceCents)
        assertEquals(10_00, tariffResult.supplementsTotalPrice)
    }

    @Test
    fun testExampleScenarioFromChallengeReadmeMd() = runTest {
        val distanceOf11KmPerSegment = { p1: LocationPoint, p2: LocationPoint -> 11000.0f }
        val route = listOf(
            createRoutePoint(timestamp = 0L),
            createRoutePoint(timestamp = 1800_000L),
        )
        val remoteDataSource = givenApiReturns(pricePerSecond = 0.01, pricePerKm = 0.20, pricePerLuggage = 5.0)
        val sut = createSut(remoteDataSource, distanceOf11KmPerSegment)

        val result = (sut.calculateTicketPrice(
            route,
            buildMap { this[SupplementType.Luggage] = 1 },
        ) as TariffCalculator.Result.Success).tariffResult

        assertEquals(2_20, result.priceOfDistanceCents)
        assertEquals(18_00, result.pricePerTotalTimeCents)
        assertEquals(5_00, result.supplementsTotalPrice)
        assertEquals(25_20, result.totalPriceCents)
    }
}