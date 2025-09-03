package com.cabify.codechallenge

import android.app.Application
import com.cabify.codechallenge.tariff.repository.RemotePriceConfigurationDataSource
import com.cabify.codechallenge.tariff.repository.model.RemotePriceConfigurationDto
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext.startKoin
import org.koin.dsl.module

class TestApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val androidModule = module {
            single<StringProvider> { AndroidResourcesStringProvider(androidContext()) }
        }
        val mocksModule = module {
            single<RemotePriceConfigurationDataSource> {
                MutableFakeRemotePriceConfigurationDataSource(
                    Result.success(
                        RemotePriceConfigurationDto(
                            pricePerKm = 1.0,
                            pricePerSecond = 1.0,
                            pricePerLuggage = null,
                        )
                    )
                )
            }
        }

        startKoin {
            androidLogger()
            androidContext(this@TestApplication)
            modules(
                androidModule,
                DI.appModule,
                mocksModule,
            )
        }
    }
}

/**
 * I had issues injecting test dependencies using KoinTestRule, so I came up with this workaround.
 */
class MutableFakeRemotePriceConfigurationDataSource(var result: Result<RemotePriceConfigurationDto>) :
    RemotePriceConfigurationDataSource {
    override suspend fun load(): Result<RemotePriceConfigurationDto> {
        return result
    }
}
