package com.cabify.codechallenge

import com.cabify.codechallenge.tariff.TariffCalculator
import com.cabify.codechallenge.tariff.repository.PriceConfigurationDataSource
import com.cabify.codechallenge.tariff.repository.PriceConfigurationRepository
import com.cabify.codechallenge.tariff.repository.RemotePriceConfigurationDataSource
import com.cabify.codechallenge.taximeter.TaximeterViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

object DI {
    val appModule = module {
        viewModel {
            TaximeterViewModel(
                tariffCalculator = get(),
                priceConfigurationRepository = get(),
                stringProvider = get(),
            )
        }
        single { TariffCalculator(priceConfigurationRepository = get()) }
        single { PriceConfigurationRepository(remoteDataSource = get()) }
        single<PriceConfigurationDataSource> { RemotePriceConfigurationDataSource() }
    }
}