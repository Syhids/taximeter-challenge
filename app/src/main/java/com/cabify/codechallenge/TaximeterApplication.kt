package com.cabify.codechallenge

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class TaximeterApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@TaximeterApplication)
            modules(
                DI.androidModule,
                DI.appModule,
                DI.mockableModule,
            )
        }
    }
}
