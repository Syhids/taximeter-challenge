@file:OptIn(ExperimentalCoroutinesApi::class)

package com.cabify.codechallenge

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cabify.codechallenge.tariff.model.PriceConfiguration
import com.cabify.codechallenge.tariff.repository.model.DiskPriceConfigurationDto
import com.cabify.codechallenge.tariff.repository.PriceConfigurationRepository
import com.cabify.codechallenge.tariff.repository.RealDiskPriceConfigurationDataSource
import com.cabify.codechallenge.tariff.repository.RealRemotePriceConfigurationDataSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.createTestCoroutineScope
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.internal.closeQuietly
import org.junit.After

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*
import org.junit.Before
import org.mockito.Mockito.spy
import org.mockito.Mockito.times
import org.mockito.Mockito.verify

/**
 * This file tests the caching strategy of the PriceConfigurationRepository. Only the server is mocked.
 *
 * I need all this coroutine stuff because somehow the datastore is not being closed after each test.
 * TODO: Move all initialization code to a @Rule or a base class
 */
@RunWith(AndroidJUnit4::class)
class PriceConfigurationRepositoryTest {
    val webServer = MockWebServer()

    private val testContext: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val testCoroutineDispatcher = StandardTestDispatcher()
    private val coroutineContext = testCoroutineDispatcher + Job()
    private val testCoroutineScope = createTestCoroutineScope(coroutineContext)

    private val testDataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
        scope = testCoroutineScope,
        produceFile = { testContext.preferencesDataStoreFile("test_price_configuration") }
    )

    @Before
    fun setUp() {
        webServer.start()
    }

    @After
    fun tearDown() {
        webServer.close()
        // Clear DataStore, and close it by cancelling the coroutine context
        runTest(coroutineContext) { testDataStore.edit { it.clear() } }
        coroutineContext.cancel()
    }

    private fun buildRealRemoteDataSource(): RealRemotePriceConfigurationDataSource {
        return RealRemotePriceConfigurationDataSource(
            webServer.url(RealRemotePriceConfigurationDataSource.path).toString()
        )
    }

    @Test
    fun givenCorrectApiResponse_whenLoadingPriceConfiguration_shouldReturnCorrectly() = runTest(coroutineContext) {
        webServer.enqueue(
            MockResponse.Builder().body(
                """|{
                          |  "price_per_km": 0.2,
                          |  "price_per_second": 0.01
                          |}""".trimMargin()
            ).build()
        )

        val remoteDataSource = buildRealRemoteDataSource()
        val diskDataSource = RealDiskPriceConfigurationDataSource(testDataStore)
        val sut = PriceConfigurationRepository(remoteDataSource, diskDataSource)

        val result = sut.load()

        assertEquals(
            PriceConfigurationRepository.Result.Success(
                PriceConfiguration(
                    pricePerKm = 0.2,
                    pricePerSecond = 0.01,
                    pricePerLuggage = 5.0, // Default value if not present in the API response. Check DefaultPricePerLuggage
                )
            ), result
        )
    }

    @Test
    fun givenApiTimeoutAndDiskInvalid_whenLoadingPriceConfiguration_shouldReturnError() = runTest(coroutineContext) {
        webServer.closeQuietly()
        val remoteDataSource = buildRealRemoteDataSource()
        val diskDataSource = RealDiskPriceConfigurationDataSource(testDataStore)
        val sut = PriceConfigurationRepository(remoteDataSource, diskDataSource)

        val result = sut.load()

        assertTrue(result is PriceConfigurationRepository.Result.RemoteFailed)
    }

    @Test
    fun givenDiskIsValid_whenLoadingPriceConfiguration_shouldReturnDiskData() = runTest(coroutineContext) {
        // Closing the server to ensure that the data comes from disk
        webServer.closeQuietly()
        val diskDataSource = RealDiskPriceConfigurationDataSource(testDataStore)
        val sut = PriceConfigurationRepository(buildRealRemoteDataSource(), diskDataSource)
        diskDataSource.save(
            DiskPriceConfigurationDto(
                pricePerKm = 0.3,
                pricePerSecond = 0.02,
                pricePerLuggage = 4.0,
            )
        )

        val result = sut.load()

        assertEquals(
            PriceConfigurationRepository.Result.Success(
                PriceConfiguration(
                    pricePerKm = 0.3,
                    pricePerSecond = 0.02,
                    pricePerLuggage = 4.0,
                )
            ), result
        )
    }

    private val aSuccessfulApiResponse = MockResponse.Builder().body(
        """|{
                  |  "price_per_km": 0.2,
                  |  "price_per_second": 0.01
                  |}""".trimMargin()
    ).build()

    @Test
    fun givenEmptyCache_whenLoadingTwice_secondLoadShouldNotAccessDiskOrApi() = runTest(coroutineContext) {
        webServer.enqueue(aSuccessfulApiResponse)
        val remoteDataSource = spy(buildRealRemoteDataSource())
        val diskDataSource = spy(RealDiskPriceConfigurationDataSource(testDataStore))
        val sut = PriceConfigurationRepository(remoteDataSource, diskDataSource)

        val firstLoad = sut.load()
        val secondLoad = sut.load()

        assertTrue(firstLoad is PriceConfigurationRepository.Result.Success)
        assertTrue(secondLoad is PriceConfigurationRepository.Result.Success)
        // Datasources should be called only once because the second load should return from memory cache
        verify(remoteDataSource, times(1)).load()
        verify(diskDataSource, times(1)).load()
    }

    @Test
    fun givenApiReturnsLuggagePrice_whenLoading_configurationShouldBeCorrect() = runTest(coroutineContext) {
        webServer.enqueue(
            MockResponse.Builder().body(
                """|{
                  |  "price_per_km": 0.2,
                  |  "price_per_second": 0.01
                  |  "price_per_luggage": 15.0
                  |}""".trimMargin()
            ).build()
        )
        val remoteDataSource = buildRealRemoteDataSource()
        val diskDataSource = RealDiskPriceConfigurationDataSource(testDataStore)
        val sut = PriceConfigurationRepository(remoteDataSource, diskDataSource)

        val result = sut.load() as PriceConfigurationRepository.Result.Success

        assertEquals(15.0, result.priceConfiguration.pricePerLuggage, 0.0)
    }
}