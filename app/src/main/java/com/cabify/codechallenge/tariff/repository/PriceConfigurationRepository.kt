package com.cabify.codechallenge.tariff.repository

import com.cabify.codechallenge.tariff.model.PriceConfiguration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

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
                    val mappedDomainData = remoteData.mapToDomain()
                    cachedPriceConfiguration = mappedDomainData
                    diskDataSource.save(remoteData.mapToDisk())
                    Result.Success(mappedDomainData)
                }, { throwable ->
                    Result.RemoteFailed(throwable)
                })
            }

            is DiskPriceConfigurationDataSource.DiskResult.Success -> {
                diskCache.priceConfiguration.mapToDomain().let {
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

    suspend fun clear() {
        cachedPriceConfiguration = null
        diskDataSource.clear()
    }
}