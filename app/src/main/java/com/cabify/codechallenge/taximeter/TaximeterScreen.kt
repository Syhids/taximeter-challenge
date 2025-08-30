package com.cabify.codechallenge.taximeter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel

@Composable
fun Taximeter() {
    val viewModel = koinViewModel<TaximeterViewModel>()

    val currentFare by viewModel.currentFare.collectAsState()
    val isRideInProgress by viewModel.isRideInProgress.collectAsState()
    val luggageNumber by viewModel.numberOfLuggages.collectAsState()

    Taximeter(
        currentFare,
        isRideInProgress,
        luggageNumber,
        { viewModel.loadTariffs() },
        { viewModel.actionButtonClicked() },
        { viewModel.addLuggageClicked() }
    )
}

@Composable
private inline fun Taximeter(
    currentFare: String,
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

        // Display the current fare
        Text(
            text = "Fare: $currentFare",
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
                    "OnGoing"
                } else {
                    "Start Ride"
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
                Text("Add Luggage")
            }

            Text(
                modifier = Modifier.align(Alignment.CenterVertically),
                text = "Number of Luggages: $luggageNumber"
            )
        }
    }
}

@Composable
@Preview(showBackground = true)
fun PreviewTaximeter() {
    Taximeter(
        currentFare = "10.5",
        isRideInProgress = false,
        luggageNumber = 3,
        {},
        {},
        {})
}