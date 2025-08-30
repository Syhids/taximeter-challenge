package com.cabify.codechallenge.tariff.repository

import com.cabify.codechallenge.tariff.model.PriceConfiguration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class PriceConfigurationRepository() {
    companion object {
        private val defaultConfiguration = PriceConfiguration(
            pricePerKm = 0.1,
            pricePerSecond = 0.027,
        )
    }

    private val backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private var cachedPriceConfiguration: PriceConfiguration? = null
    private val remoteDataSource: PriceConfigurationRemoteDataSource =
        PriceConfigurationRemoteDataSource()

    suspend fun load(): PriceConfiguration {
        if (cachedPriceConfiguration == null) {
            val result = remoteDataSource.load()
            cachedPriceConfiguration = result.getOrElse { defaultConfiguration }
        }
        return cachedPriceConfiguration!!
    }

    fun loadAsync() {
        backgroundScope.launch {
            load()
        }
    }
}

class InvalidResponseCodeException(responseCode: Int) :
    RuntimeException("Invalid response code: $responseCode")