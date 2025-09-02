package com.cabify.codechallenge.tariff.repository

import com.cabify.codechallenge.tariff.model.PriceConfiguration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

private fun DiskPriceConfigurationDataSource.PriceConfigurationDto.map(): PriceConfiguration {
    return PriceConfiguration(
        pricePerKm = this.pricePerKm,
        pricePerSecond = this.pricePerSecond,
    )
}

private fun PriceConfiguration.mapToDisk(): DiskPriceConfigurationDataSource.PriceConfigurationDto {
    return DiskPriceConfigurationDataSource.PriceConfigurationDto(
        pricePerKm = this.pricePerKm,
        pricePerSecond = this.pricePerSecond,
    )
}

class PriceConfigurationRepository(
    private val remoteDataSource: RemotePriceConfigurationDataSource,
    private val diskDataSource: DiskPriceConfigurationDataSource,
) {
    sealed class Result {
        data class Success(val priceConfiguration: PriceConfiguration) : Result()
        data class RemoteFailed(val exception: Throwable) : Result()
    }

    private val backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private var cachedPriceConfiguration: PriceConfiguration? = null

    // TODO: Implement cache time expiration
    suspend fun load(): Result {
        cachedPriceConfiguration?.let {
            return Result.Success(it)
        }

        val diskCache = diskDataSource.load()

        return when (diskCache) {
            is DiskPriceConfigurationDataSource.DiskResult.NotValid -> {
                val remoteDataResult = remoteDataSource.load()

                remoteDataResult.fold({ remoteData ->
                    cachedPriceConfiguration = remoteData
                    diskDataSource.save(remoteData.mapToDisk())
                    Result.Success(remoteData)
                }, { throwable ->
                    Result.RemoteFailed(throwable)
                })
            }

            is DiskPriceConfigurationDataSource.DiskResult.Success -> {
                diskCache.priceConfiguration.map().let {
                    cachedPriceConfiguration = it
                    Result.Success(it)
                }
            }
        }
    }

    fun loadAsync() {
        backgroundScope.launch {
            load()
        }
    }
}