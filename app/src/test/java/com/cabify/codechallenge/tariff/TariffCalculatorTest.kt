package com.cabify.codechallenge.tariff

import com.cabify.codechallenge.tariff.model.PriceConfiguration
import com.cabify.codechallenge.tariff.repository.PriceConfigurationDataSource
import com.cabify.codechallenge.tariff.repository.PriceConfigurationRepository

class TariffCalculatorTest {
    class StubPriceConfigurationDataSource(val value : Result<PriceConfiguration>) : PriceConfigurationDataSource {
        override suspend fun load(): Result<PriceConfiguration> {
            return value
        }
    }

    lateinit var remoteDataSource: PriceConfigurationDataSource
    lateinit var repo : PriceConfigurationRepository

    lateinit var sut: TariffCalculator

    private fun createSut(remoteDataSource: PriceConfigurationDataSource) : TariffCalculator {
        val repo = PriceConfigurationRepository(remoteDataSource)
        return TariffCalculator(repo)
    }
}