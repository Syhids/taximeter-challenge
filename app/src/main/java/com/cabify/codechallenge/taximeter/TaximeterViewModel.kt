package com.cabify.codechallenge.taximeter

import android.text.format.Formatter
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cabify.codechallenge.location.ExecutionConfiguration
import com.cabify.codechallenge.location.LocationPoint
import com.cabify.codechallenge.location.LocationProvider
import com.cabify.codechallenge.location.Route
import com.cabify.codechallenge.tariff.TariffCalculator
import com.cabify.codechallenge.tariff.repository.PriceConfigurationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import kotlin.String

class TaximeterViewModel(
    private val tariffCalculator: TariffCalculator,
    private val priceConfigurationRepository: PriceConfigurationRepository
) : ViewModel() {

    // Hardcoded currency since we are receiving Euros from backend
    private val euroFormatter = NumberFormat.getCurrencyInstance(Locale.getDefault())
        .also { it.currency = Currency.getInstance("EUR") }
    private val timeFormatter: (timeSeconds: Int) -> String = { timeSeconds ->
        val minutesPart = timeSeconds / 60
        val secondsPart = timeSeconds % 60
        String.format(Locale.getDefault(), "%02d:%02d", minutesPart, secondsPart)
    }
    private val distanceFormatter: (distanceKm: Double) -> String = { distanceKm ->
        when {
            distanceKm < 1.0 -> String.format(Locale.getDefault(), "%.0f m", distanceKm * 1000.0)
            else -> String.format(Locale.getDefault(), "%.2f km", distanceKm)
        }
    }

    private fun formatPrice(cents: Int): String = euroFormatter.format(cents / 100.0)

    fun formatTime(seconds: Int): String = when {
        seconds <= 0 -> "-"
        else -> timeFormatter(seconds)
    }

    private fun formatDistance(km: Double): String = when {
        km <= 0.0 -> "-"
        else -> distanceFormatter(km)
    }

    val currentFare = MutableStateFlow(formatPrice(0))
    val rideTime = MutableStateFlow(formatTime(0))
    val rideDistance = MutableStateFlow(formatDistance(0.0))
    val numberOfLuggages = MutableStateFlow(0)
    val isRideInProgress = MutableStateFlow(false)
    private val routePassed = mutableListOf<LocationPoint>()

    fun onShown() {
        priceConfigurationRepository.loadAsync()
    }

    fun startRide() {
        routePassed.clear()
        isRideInProgress.value = true
        viewModelScope.launch {
            LocationProvider.getRouteFlow(Route.Route1, ExecutionConfiguration.Default).collect {
                routePassed.add(it)
                refreshTicketPrice()
            }
            finishRide()
        }
    }

    private suspend fun refreshTicketPrice() {
        val result = tariffCalculator.calculateTicketPrice(
            routePassed.toList(), numberOfLuggages.value
        )
        currentFare.value = formatPrice(result.totalPriceCents)
        rideTime.value = formatTime(result.totalTimeSeconds)
        rideDistance.value = formatDistance(result.distanceKm)
    }

    private fun finishRide() {
        isRideInProgress.value = false
    }

    fun addLuggageClicked() {
        numberOfLuggages.value += 1

        viewModelScope.launch {
            refreshTicketPrice()
        }
    }

    fun removeLuggageClicked() {
        if (numberOfLuggages.value > 0) {
            numberOfLuggages.value -= 1

            viewModelScope.launch {
                refreshTicketPrice()
            }
        }
    }

    fun actionButtonClicked() {
        if (isRideInProgress.value) {
            finishRide()
        } else {
            startRide()
        }
    }
}