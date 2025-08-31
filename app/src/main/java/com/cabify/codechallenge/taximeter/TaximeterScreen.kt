package com.cabify.codechallenge.taximeter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cabify.codechallenge.R
import org.koin.androidx.compose.koinViewModel

@Composable
fun Taximeter() {
    val viewModel = koinViewModel<TaximeterViewModel>()

    val currentFare by viewModel.currentFare.collectAsState()
    val time by viewModel.rideTime.collectAsState()
    val distance by viewModel.rideDistance.collectAsState()
    val isRideInProgress by viewModel.isRideInProgress.collectAsState()
    val luggageNumber by viewModel.numberOfLuggages.collectAsState()

    Taximeter(
        currentFare,
        time,
        distance,
        isRideInProgress,
        luggageNumber,
        { viewModel.onShown() },
        { viewModel.actionButtonClicked() },
        { viewModel.addLuggageClicked() }
    )
}

@Composable
private fun TopRow(title: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = value,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private inline fun Taximeter(
    currentFare: String,
    time: String,
    distance: String,
    isRideInProgress: Boolean,
    luggageNumber: Int,
    crossinline onShown: () -> Unit,
    crossinline onStartRideClick: () -> Unit,
    crossinline onAddLuggageClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        LaunchedEffect(key1 = Unit) {
            onShown()
        }

        Spacer(modifier = Modifier.height(16.dp))

        TopRow(stringResource(R.string.time_as_duration), time)

        Spacer(modifier = Modifier.height(8.dp))

        TopRow(stringResource(R.string.distance), distance)

        // Display the current fare
        Text(
            text = stringResource(R.string.fare_is_x, currentFare),
            modifier = Modifier.padding(16.dp)
        )

        // Buttons for starting
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onStartRideClick() },
            enabled = !isRideInProgress
        ) {
            Text(
                text = if (isRideInProgress) {
                    stringResource(R.string.ride_status_ongoing)
                } else {
                    stringResource(R.string.action_start_ride)
                },
            )
        }

        // Buttons for applying discounts and surcharges
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Button(onClick = { onAddLuggageClick() }) {
                Text(stringResource(R.string.add_luggage))
            }

            Text(
                modifier = Modifier.align(Alignment.CenterVertically),
                text = stringResource(R.string.number_of_luggages_is_x, luggageNumber)
            )
        }
    }
}

@Composable
@Preview(showBackground = true)
fun PreviewTaximeter() {
    Taximeter(
        currentFare = "10.5",
        time = "1m 30s",
        distance = "2.5 km",
        isRideInProgress = false,
        luggageNumber = 3,
        {},
        {},
        {})
}