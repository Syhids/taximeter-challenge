package com.cabify.codechallenge.tariff.repository

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.cabify.codechallenge.Mockable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

interface DiskPriceConfigurationDataSource {
    suspend fun load(): DiskResult
    suspend fun save(obj: PriceConfigurationDto)

    sealed class DiskResult {
        data class Success(val priceConfiguration: PriceConfigurationDto) : DiskResult()
        data class NotValid(val e: Throwable? = null) : DiskResult()
    }

    data class PriceConfigurationDto(
        val pricePerKm: Double,
        val pricePerSecond: Double,
    )
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "price_configuration")

@Mockable
class RealDiskPriceConfigurationDataSource(
    private val dataStore: DataStore<Preferences>
) : DiskPriceConfigurationDataSource {

    constructor(context: Context) : this(context.dataStore)

    private val pricePerKm = doublePreferencesKey("price_per_km")
    private val pricePerSecond = doublePreferencesKey("price_per_second")

    override suspend fun load(): DiskPriceConfigurationDataSource.DiskResult {
        try {
            return dataStore.data.map {
                val perKm = it[pricePerKm]
                val perSecond = it[pricePerSecond]

                when {
                    perKm == null || perSecond == null -> DiskPriceConfigurationDataSource.DiskResult.NotValid()
                    else -> DiskPriceConfigurationDataSource.DiskResult.Success(
                        DiskPriceConfigurationDataSource.PriceConfigurationDto(
                            pricePerKm = perKm,
                            pricePerSecond = perSecond,
                        )
                    )
                }
            }.first()
        } catch (e: CorruptionException) {
            return DiskPriceConfigurationDataSource.DiskResult.NotValid(e)
        }
    }

    override suspend fun save(obj: DiskPriceConfigurationDataSource.PriceConfigurationDto) {
        dataStore.edit { prefs ->
            prefs[pricePerKm] = obj.pricePerKm
            prefs[pricePerSecond] = obj.pricePerSecond
        }
    }
}