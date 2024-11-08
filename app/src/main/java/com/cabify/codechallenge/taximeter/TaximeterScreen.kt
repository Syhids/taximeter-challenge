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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun Taximeter(
    viewModel: TaximeterViewModel = remember { TaximeterViewModel() },
) {

    val currentFare = viewModel.currentFare.collectAsState()
    val isRideInProgress = viewModel.isRideInProgress.collectAsState()
    val luggageNumber = viewModel.numberOfLuggages.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        LaunchedEffect(key1 = Unit) {
            viewModel.loadTariffs()
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Display the current fare
        Text(
            text = "Fare: ${currentFare.value}",
            modifier = Modifier.padding(16.dp)
        )

        // Buttons for starting
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { viewModel.actionButtonClicked() },
            enabled = !isRideInProgress.value) {
            Text(
                text = if (isRideInProgress.value) {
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

            Button(onClick = { viewModel.addLuggageClicked() }) {
                Text("Add Luggage")
            }

            Text(
                modifier = Modifier.align(Alignment.CenterVertically),
                text = "Number of Luggages: ${luggageNumber.value}"
            )
        }
    }
}

@Composable
@Preview(showBackground = true)
fun PreviewTaximeter() {
    Taximeter()
}