package com.cabify.codechallenge.tariff.repository

import com.cabify.codechallenge.Mockable
import com.cabify.codechallenge.tariff.repository.model.RemotePriceConfigurationDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okio.use

interface RemotePriceConfigurationDataSource {
    suspend fun load(): Result<RemotePriceConfigurationDto>
}

@Mockable
class RealRemotePriceConfigurationDataSource(
    private val apiUrl: String = "https://gist.githubusercontent.com$path"
) : RemotePriceConfigurationDataSource {
    private val httpClient = OkHttpClient.Builder().build()

    companion object {
        @Suppress("ConstPropertyName")
        const val path =
            "/alhimacabify/a535399cd77a94f1b67e50d2d41258e1/raw/5bdccd0a0f060d23325d613fb513f942ad9315b0/priceconfig.json"
    }

    override suspend fun load(): Result<RemotePriceConfigurationDto> = withContext(Dispatchers.IO) {
        try {
            httpClient.newCall(Request.Builder().url(apiUrl).build()).execute().use { response ->
                val responseBody = response.body.string()
                return@withContext Result.success(responseBody.decode())
            }
        } catch (e: Exception) {
            return@withContext Result.failure(e)
        }
    }

    private val jsonDecoder = Json {
        // When false, Dtos don't need to explicitly set a default value to nullable properties
        explicitNulls = false
    }

    private fun String.decode(): RemotePriceConfigurationDto {
        return jsonDecoder.decodeFromString(this)
    }
}