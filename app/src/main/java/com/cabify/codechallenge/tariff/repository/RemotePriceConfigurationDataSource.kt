package com.cabify.codechallenge.tariff.repository

import com.cabify.codechallenge.Mockable
import com.cabify.codechallenge.tariff.repository.model.RemotePriceConfigurationDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

interface RemotePriceConfigurationDataSource {
    suspend fun load(): Result<RemotePriceConfigurationDto>
}

@Mockable
class RealRemotePriceConfigurationDataSource(
    private val apiUrl: String = "https://gist.githubusercontent.com$path"
) : RemotePriceConfigurationDataSource {

    companion object {
        @Suppress("ConstPropertyName")
        const val path =
            "/alhimacabify/a535399cd77a94f1b67e50d2d41258e1/raw/5bdccd0a0f060d23325d613fb513f942ad9315b0/priceconfig.json"
    }

    override suspend fun load(): Result<RemotePriceConfigurationDto> = withContext(Dispatchers.IO) {
        try {
            val url: URL = URI.create(apiUrl).toURL()
            val connection: HttpURLConnection = url.openConnection() as HttpURLConnection

            //Request method: GET
            connection.requestMethod = "GET"

            // Response code
            val responseCode: Int = connection.responseCode
            println("Response Code: $responseCode")

            if (responseCode == HttpURLConnection.HTTP_OK) {
                // Read and print the response data
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                var line: String?
                val response = StringBuilder()

                while (reader.readLine().also { line = it } != null) {
                    response.append(line)
                }

                reader.close()
                connection.disconnect()
                return@withContext Result.success(response.decode())
            } else {
                connection.disconnect()
                return@withContext Result.failure(InvalidResponseCodeException(responseCode))
            }
        } catch (e: Exception) {
            return@withContext Result.failure(e)
        }
    }

    private val jsonDecoder = Json {
        // When false, Dtos don't need to explicitly set a default value to nullable properties
        explicitNulls = false
    }

    private fun java.lang.StringBuilder.decode(): RemotePriceConfigurationDto {
        return jsonDecoder.decodeFromString(toString())
    }
}

class InvalidResponseCodeException(responseCode: Int) :
    RuntimeException("Invalid response code: $responseCode")