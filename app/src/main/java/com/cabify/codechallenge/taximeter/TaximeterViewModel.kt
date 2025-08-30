package com.cabify.codechallenge.taximeter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cabify.codechallenge.location.ExecutionConfiguration
import com.cabify.codechallenge.location.LocationPoint
import com.cabify.codechallenge.location.LocationProvider
import com.cabify.codechallenge.location.Route
import com.cabify.codechallenge.tariff.TariffCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class TaximeterViewModel(
    private val tariffCalculator: TariffCalculator,
): ViewModel() {

    val currentFare = MutableStateFlow(0.0)
    val numberOfLuggages = MutableStateFlow(0)
    val isRideInProgress = MutableStateFlow(false)
    private val routePassed = mutableListOf<LocationPoint>()

    fun loadTariffs() {
        tariffCalculator.getTariffs()
    }

    fun startRide() {
        routePassed.clear()
        isRideInProgress.value = true
        viewModelScope.launch {
            LocationProvider.getRouteFlow(Route.Route1, ExecutionConfiguration.Default).collect {
                routePassed.add(it)
                calculateTicketPrice()
            }
            finishRide()
        }
    }

    private suspend fun calculateTicketPrice() {
        currentFare.value = tariffCalculator.calculateTicketPrice(
            routePassed.toList(), numberOfLuggages.value
        )
    }

    private fun finishRide() {
        isRideInProgress.value = false
    }

    fun addLuggageClicked() {
        numberOfLuggages.value += 1
        viewModelScope.launch {
            calculateTicketPrice()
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