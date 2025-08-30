package com.cabify.codechallenge.taximeter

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
import java.util.Locale

class TaximeterViewModel(
    private val tariffCalculator: TariffCalculator,
    private val priceConfigurationRepository: PriceConfigurationRepository
) : ViewModel() {

    // Hardcoded Locale since we are using Euros. Maybe should we send the locale from backend?
    private val formatter = NumberFormat.getCurrencyInstance(Locale("es", "ES"))

    private fun formatPrice(cents: Int): String {
        return formatter.format(cents / 100.0)
    }

    val currentFare = MutableStateFlow(formatPrice(0))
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
        val cents = tariffCalculator.calculateTicketPrice(
            routePassed.toList(), numberOfLuggages.value
        )
        currentFare.value = formatPrice(cents)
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

    fun actionButtonClicked() {
        if (isRideInProgress.value) {
            finishRide()
        } else {
            startRide()
        }
    }
}