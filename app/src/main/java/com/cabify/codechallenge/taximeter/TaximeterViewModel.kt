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
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import kotlin.String
import kotlin.math.max

class TaximeterViewModel(
    private val tariffCalculator: TariffCalculator,
    private val priceConfigurationRepository: PriceConfigurationRepository,
    private val stringProvider: StringProvider,
) : ViewModel() {

    sealed class PriceBreakdownState {
        data object Empty : PriceBreakdownState()
        data class Loaded(
            val items: List<PriceBreakdownItem>,
        ) : PriceBreakdownState()

        data class PriceBreakdownItem(val titleText: String, val valueText: String)
    }

    enum class SupplementType { Luggage }

    data class SupplementItemState(
        val type: SupplementType,
        val text: String,
        val amount: Int,
    )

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
    val isRideInProgress = MutableStateFlow(false)
    private val routePassed = mutableListOf<LocationPoint>()

    private val _supplements = MutableStateFlow<List<SupplementItemState>>(SupplementType.entries.map { type ->
        // Initial state for supplements
        val title = when (type) {
            SupplementType.Luggage -> stringProvider.getString(R.string.luggage)
        }
        SupplementItemState(type, title, 0)
    })
    val supplements: StateFlow<List<SupplementItemState>> = _supplements.asStateFlow()

    val priceBreakdownState = MutableStateFlow<PriceBreakdownState>(PriceBreakdownState.Empty)

    fun onShown() {
        priceConfigurationRepository.loadAsync()
    }

    fun startRide() {
        routePassed.clear()
        isRideInProgress.value = true
        // Reset supplements
        _supplements.update { list -> list.map { it.copy(amount = 0) } }
        viewModelScope.launch {
            LocationProvider.getRouteFlow(Route.Route1, Configuration.executionMode).collect {
                routePassed.add(it)
                refreshTicketPrice()
            }
            finishRide()
        }
    }

    private suspend fun refreshTicketPrice() {
        val supplementsAmount = supplements.value.associate { it.type to it.amount }
        val tariff = when (val calculatorResult = tariffCalculator.calculateTicketPrice(
            routePassed.toList(), supplementsAmount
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

                tariff.pricesPerSupplement.forEach { (type, costCents) ->
                    val amount = supplementsAmount.getValue(type)
                    if (amount > 0) {
                        val item = PriceBreakdownItem(
                            titleText = when (type) {
                                SupplementType.Luggage -> stringProvider.getString(R.string.luggage_per_x_is, amount)
                            },
                            valueText = formatPrice(costCents),
                        )
                        add(item)
                    }
                }

                add(PriceBreakdownItem(stringProvider.getString(R.string.total_price_is), totalPriceFormatted))
            }
        )
        rideTime.value = formatTime(tariff.totalTimeSeconds, TimeFormat.Detailed)
        rideDistance.value = distanceFormatted
    }

    private fun finishRide() {
        isRideInProgress.value = false
    }

    fun onSupplementUnitRemoved(type: SupplementType) {
        _supplements.update { list ->
            list.map { listItem ->
                if (listItem.type == type)
                    listItem.copy(amount = max(0, listItem.amount - 1))
                else listItem
            }
        }
        viewModelScope.launch {
            refreshTicketPrice()
        }
    }

    fun onSupplementUnitAdded(type: SupplementType) {
        _supplements.update { list ->
            list.map { listItem ->
                if (listItem.type == type)
                    listItem.copy(amount = listItem.amount + 1)
                else listItem
            }
        }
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