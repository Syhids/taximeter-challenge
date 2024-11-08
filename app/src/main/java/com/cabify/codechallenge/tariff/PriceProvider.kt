package com.cabify.codechallenge.tariff

import com.cabify.codechallenge.tariff.model.PriceConfiguration
import com.google.gson.Gson
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

class PriceProvider {

    companion object {
        private val defaultConfiguration = PriceConfiguration(
            pricePerKm = 0.1,
            pricePerSecond = 0.027,
        )
    }

    fun getPriceConfiguration(): PriceConfiguration {
        return getTariffsFromEndPoint()
    }


    private fun getTariffsFromEndPoint(): PriceConfiguration {
        val apiUrl =
            "https://gist.githubusercontent.com/alhimacabify/a535399cd77a94f1b67e50d2d41258e1/raw/5bdccd0a0f060d23325d613fb513f942ad9315b0/priceconfig.json" //API endpoint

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
                return response.toDomain()
            } else {
                connection.disconnect()
                return defaultConfiguration
            }
        } catch (e: Exception) {
            return defaultConfiguration
        }
    }

}

private fun java.lang.StringBuilder.toDomain(): PriceConfiguration {
    return Gson().fromJson(toString(), PriceConfiguration::class.java)
}
