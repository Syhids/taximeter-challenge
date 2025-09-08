package com.cabify.codechallenge

import com.cabify.codechallenge.tariff.RealSupplementPriceProvider
import com.cabify.codechallenge.tariff.SupplementPriceProvider
import com.cabify.codechallenge.tariff.TariffCalculator
import com.cabify.codechallenge.tariff.repository.DiskPriceConfigurationDataSource
import com.cabify.codechallenge.tariff.repository.RemotePriceConfigurationDataSource
import com.cabify.codechallenge.tariff.repository.PriceConfigurationRepository
import com.cabify.codechallenge.tariff.repository.RealDiskPriceConfigurationDataSource
import com.cabify.codechallenge.tariff.repository.RealRemotePriceConfigurationDataSource
import com.cabify.codechallenge.taximeter.TaximeterViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

object DI {
    val androidModule = module {
        single<StringProvider> { AndroidResourcesStringProvider(androidContext()) }
    }
    val appModule = module {
        viewModel {
            TaximeterViewModel(
                tariffCalculator = get(),
                priceConfigurationRepository = get(),
                stringProvider = get(),
            )
        }
        single<SupplementPriceProvider> { RealSupplementPriceProvider() }
        single { TariffCalculator(priceConfigurationRepository = get(), supplementPriceProvider = get()) }
        single { PriceConfigurationRepository(remoteDataSource = get(), diskDataSource = get()) }
        single<DiskPriceConfigurationDataSource> { RealDiskPriceConfigurationDataSource(androidContext()) }
    }
    val mockableModule = module {
        single<RemotePriceConfigurationDataSource> { RealRemotePriceConfigurationDataSource() }
    }
}