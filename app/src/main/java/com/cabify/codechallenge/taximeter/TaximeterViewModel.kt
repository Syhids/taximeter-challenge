package com.cabify.codechallenge.taximeter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cabify.codechallenge.Configuration
import com.cabify.codechallenge.R
import com.cabify.codechallenge.StringProvider
import com.cabify.codechallenge.location.LocationPoint
import com.cabify.codechallenge.location.LocationProvider
import com.cabify.codechallenge.location.Route
import com.cabify.codechallenge.tariff.TariffCalculator
import com.cabify.codechallenge.tariff.repository.PriceConfigurationRepository
import com.cabify.codechallenge.taximeter.TaximeterTimeFormatter.TimeFormat
import com.cabify.codechallenge.taximeter.TaximeterViewModel.PriceBreakdownState.PriceBreakdownItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import kotlin.String

class TaximeterViewModel(
    private val tariffCalculator: TariffCalculator,
    private val priceConfigurationRepository: PriceConfigurationRepository,
    private val stringProvider: StringProvider,
) : ViewModel() {

    sealed class PriceBreakdownState {
        data object Empty : PriceBreakdownState()
        data class Loaded(
            var items: List<PriceBreakdownItem>,
        ) : PriceBreakdownState()

        data class PriceBreakdownItem(val titleText: String, val valueText: String)
    }

    // Hardcoded currency since we are receiving Euros from backend
    private val euroFormatter = NumberFormat.getCurrencyInstance(Locale.getDefault())
        .also { it.currency = Currency.getInstance("EUR") }

    private val taximeterTimeFormatter = TaximeterTimeFormatter()
    private val distanceFormatter = TaximeterDistanceFormatter()

    private fun formatPrice(cents: Int): String = euroFormatter.format(cents / 100.0)

    private fun formatTime(seconds: Int, timeFormat: TimeFormat): String =
        taximeterTimeFormatter.format(seconds, timeFormat)

    private fun formatDistance(km: Double): String = distanceFormatter.format(km)

    val rideTime = MutableStateFlow(formatTime(0, TimeFormat.Short))
    val rideDistance = MutableStateFlow(formatDistance(0.0))
    val numberOfPiecesOfLuggage = MutableStateFlow(0)
    val isRideInProgress = MutableStateFlow(false)
    private val routePassed = mutableListOf<LocationPoint>()

    val priceBreakdownState = MutableStateFlow<PriceBreakdownState>(PriceBreakdownState.Empty)

    fun onShown() {
        priceConfigurationRepository.loadAsync()
    }

    fun startRide() {
        routePassed.clear()
        isRideInProgress.value = true
        viewModelScope.launch {
            LocationProvider.getRouteFlow(Route.Route1, Configuration.executionMode).collect {
                routePassed.add(it)
                refreshTicketPrice()
            }
            finishRide()
        }
    }

    private suspend fun refreshTicketPrice() {
        val tariff = when (val calculatorResult = tariffCalculator.calculateTicketPrice(
            routePassed.toList(), numberOfPiecesOfLuggage.value
        )) {
            is TariffCalculator.Result.Success -> calculatorResult.tariffResult
            // Only one branch because the calculator is prepared for future changes (to show connectivity errors)
        }

        val distanceFormatted = formatDistance(tariff.distanceKm)
        val totalPriceFormatted = formatPrice(tariff.totalPriceCents)

        priceBreakdownState.value = PriceBreakdownState.Loaded(
            buildList {
                add(
                    PriceBreakdownItem(
                        stringProvider.getString(R.string.distance_cost_per_x_is, distanceFormatted),
                        formatPrice(tariff.priceOfDistanceCents)
                    )
                )
                add(
                    PriceBreakdownItem(
                        stringProvider.getString(
                            R.string.time_cost_per_x_is,
                            formatTime(tariff.totalTimeSeconds, TimeFormat.Short)
                        ),
                        formatPrice(tariff.pricePerTotalTimeCents)
                    )
                )
                if (tariff.priceLuggageTotalCents > 0) {
                    add(
                        PriceBreakdownItem(
                            stringProvider.getString(R.string.luggage_per_x_is, numberOfPiecesOfLuggage.value),
                            formatPrice(tariff.priceLuggageTotalCents)
                        )
                    )
                }
                add(PriceBreakdownItem("Total:", totalPriceFormatted))
            }
        )
        rideTime.value = formatTime(tariff.totalTimeSeconds, TimeFormat.Detailed)
        rideDistance.value = distanceFormatted
    }

    private fun finishRide() {
        isRideInProgress.value = false
    }

    fun addLuggageClicked() {
        numberOfPiecesOfLuggage.value += 1

        viewModelScope.launch {
            refreshTicketPrice()
        }
    }

    fun removeLuggageClicked() {
        if (numberOfPiecesOfLuggage.value > 0) {
            numberOfPiecesOfLuggage.value -= 1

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