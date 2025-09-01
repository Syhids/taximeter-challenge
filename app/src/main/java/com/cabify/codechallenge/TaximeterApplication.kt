package com.cabify.codechallenge

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.dsl.module

class TaximeterApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        val androidModule = module {
            single<StringProvider> { AndroidResourcesStringProvider(androidContext()) }
        }

        startKoin {
            androidLogger()
            androidContext(this@TaximeterApplication)
            modules(
                androidModule,
                DI.appModule,
            )
        }
    }
}
