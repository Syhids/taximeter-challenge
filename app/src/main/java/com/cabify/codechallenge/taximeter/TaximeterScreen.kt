package com.cabify.codechallenge.taximeter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cabify.codechallenge.R
import com.cabify.codechallenge.ui.theme.CodeChallengeTheme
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
        { viewModel.addLuggageClicked() },
        { viewModel.removeLuggageClicked() },
    )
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
    crossinline onRemoveLuggageClick: () -> Unit,
) {
    LaunchedEffect(key1 = Unit) {
        onShown()
    }

    Scaffold(
        bottomBar = {
            Button(
                modifier = Modifier
                    .padding(16.dp, 0.dp, 16.dp, 8.dp)
                    .fillMaxWidth(),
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
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp, 16.dp, 16.dp, innerPadding.calculateBottomPadding()),
        ) {

            Spacer(modifier = Modifier.height(32.dp))

            TopRow(
                icon = painterResource(R.drawable.rounded_av_timer_24),
                title = stringResource(R.string.time_as_duration),
                value = time
            )

            Spacer(modifier = Modifier.height(8.dp))

            TopRow(
                icon = painterResource(R.drawable.rounded_conversion_path_24),
                title = stringResource(R.string.distance),
                value = distance
            )

            Spacer(modifier = Modifier.height(40.dp))

            Header(stringResource(R.string.supplements))

            SupplementRow(
                icon = painterResource(R.drawable.rounded_checked_bag_24),
                text = stringResource(R.string.luggage),
                amount = luggageNumber,
                onRemoveClick = { onRemoveLuggageClick() },
                onAddClick = { onAddLuggageClick() },
            )

            // Display the current fare
            Text(
                text = stringResource(R.string.fare_is_x, currentFare),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun TopRow(icon: Painter, title: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon, contentDescription = title,
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.width(4.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.defaultMinSize(98.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SupplementRow(icon: Painter, text: String, amount: Int, onRemoveClick: () -> Unit, onAddClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = text, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(4.dp))
        Text(text, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(16.dp))

        IconButton(onClick = { onRemoveClick() }, enabled = amount > 0) {
            Icon(painterResource(R.drawable.rounded_remove_24), contentDescription = stringResource(R.string.remove))
        }

        Text("$amount")

        IconButton(onClick = { onAddClick() }) {
            Icon(painterResource(R.drawable.rounded_add_24), contentDescription = stringResource(R.string.add))
        }
    }
}

@Composable
private fun Header(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge)
    Spacer(modifier = Modifier.height(4.dp))
    HorizontalDivider()
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
@Preview(showBackground = true)
fun PreviewTaximeter() {
    CodeChallengeTheme {
        Taximeter(
            currentFare = "10.5",
            time = "1m 30s",
            distance = "2.5 km",
            isRideInProgress = false,
            luggageNumber = 3,
            {},
            {},
            {},
            {})
    }
}