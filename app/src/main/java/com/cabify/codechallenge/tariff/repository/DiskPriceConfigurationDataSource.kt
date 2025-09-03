package com.cabify.codechallenge.tariff.repository

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.cabify.codechallenge.Mockable
import com.cabify.codechallenge.tariff.repository.model.DiskPriceConfigurationDto
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

interface DiskPriceConfigurationDataSource {
    suspend fun load(): DiskResult
    suspend fun save(obj: DiskPriceConfigurationDto)
    suspend fun clear()

    sealed class DiskResult {
        data class Success(val priceConfiguration: DiskPriceConfigurationDto) : DiskResult()
        data class NotValid(val e: Throwable? = null) : DiskResult()
    }
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "price_configuration")

@Mockable
class RealDiskPriceConfigurationDataSource(
    private val dataStore: DataStore<Preferences>
) : DiskPriceConfigurationDataSource {

    constructor(context: Context) : this(context.dataStore)

    private val pricePerKm = doublePreferencesKey("price_per_km")
    private val pricePerSecond = doublePreferencesKey("price_per_second")
    private val pricePerLuggage = doublePreferencesKey("price_per_luggage")

    override suspend fun load(): DiskPriceConfigurationDataSource.DiskResult {
        try {
            return dataStore.data.map {
                val perKm = it[pricePerKm]
                val perSecond = it[pricePerSecond]
                val perLuggage = it[pricePerLuggage]

                when {
                    perKm == null || perSecond == null -> DiskPriceConfigurationDataSource.DiskResult.NotValid()
                    else -> DiskPriceConfigurationDataSource.DiskResult.Success(
                        DiskPriceConfigurationDto(
                            pricePerKm = perKm,
                            pricePerSecond = perSecond,
                            pricePerLuggage = perLuggage,
                        )
                    )
                }
            }.first()
        } catch (e: CorruptionException) {
            return DiskPriceConfigurationDataSource.DiskResult.NotValid(e)
        }
    }

    override suspend fun save(obj: DiskPriceConfigurationDto) {
        dataStore.edit { prefs ->
            prefs[pricePerKm] = obj.pricePerKm
            prefs[pricePerSecond] = obj.pricePerSecond
            if (obj.pricePerLuggage != null) {
                prefs[pricePerLuggage] = obj.pricePerLuggage
            } else {
                prefs.remove(pricePerLuggage)
            }
        }
    }

    override suspend fun clear() {
        dataStore.edit { it.clear() }
    }
}