package com.cabify.codechallenge.taximeter

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cabify.codechallenge.R
import com.cabify.codechallenge.taximeter.TaximeterViewModel.PriceBreakdownState
import com.cabify.codechallenge.taximeter.TaximeterViewModel.PriceBreakdownState.PriceBreakdownItem
import com.cabify.codechallenge.taximeter.TaximeterViewModel.SupplementItemState
import com.cabify.codechallenge.taximeter.TaximeterViewModel.SupplementType
import com.cabify.codechallenge.ui.theme.CodeChallengeTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun Taximeter() {
    val viewModel = koinViewModel<TaximeterViewModel>()

    val priceBreakdownState by viewModel.priceBreakdownState.collectAsState()
    val time by viewModel.rideTime.collectAsState()
    val distance by viewModel.rideDistance.collectAsState()
    val isRideInProgress by viewModel.isRideInProgress.collectAsState()
    val supplementsState by viewModel.supplements.collectAsState()

    Taximeter(
        time,
        distance,
        priceBreakdownState,
        supplementsState,
        isRideInProgress,
        { viewModel.onShown() },
        { viewModel.actionButtonClicked() },
        { supplementType: SupplementType -> viewModel.onSupplementUnitRemoved(supplementType) },
        { supplementType: SupplementType -> viewModel.onSupplementUnitAdded(supplementType) },
    )
}

// Inlining so we don't have 2 Taximeter composables when debugging
@Suppress("NOTHING_TO_INLINE")
@Composable
private inline fun Taximeter(
    time: String,
    distance: String,
    priceBreakdownState: PriceBreakdownState,
    supplementsState: List<SupplementItemState>,
    isRideInProgress: Boolean,
    noinline onShown: () -> Unit,
    noinline onStartRideClick: () -> Unit,
    noinline onSupplementRemoved: (SupplementType) -> Unit,
    noinline onSupplementAdded: (SupplementType) -> Unit,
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
                onClick = onStartRideClick,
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
                // Adding scroll just in case. If supplements grow, the layout could be very tall
                .verticalScroll(rememberScrollState())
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

            supplementsState.forEach { item ->
                SupplementRow(
                    type = item.type,
                    text = item.text,
                    amount = item.amount,
                    editable = isRideInProgress,
                    onRemoveClick = onSupplementRemoved,
                    onAddClick = onSupplementAdded,
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            AnimatedVisibility(priceBreakdownState is PriceBreakdownState.Loaded) {
                Column {
                    when (priceBreakdownState) {
                        PriceBreakdownState.Empty -> {}
                        is PriceBreakdownState.Loaded -> {
                            Header(stringResource(R.string.price_breakdown))
                            val priceBreakdownItems = priceBreakdownState.items
                            priceBreakdownItems.forEachIndexed { index, item ->
                                PriceBreakdownRow(item.titleText, item.valueText)
                                if (index != priceBreakdownItems.lastIndex) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PriceBreakdownRow(title: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                shape = RoundedCornerShape(2.dp)
            )
            .padding(8.dp, 4.dp)
    ) {
        Text(
            text = title,
            overflow = TextOverflow.MiddleEllipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
        )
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
            icon,
            contentDescription = title,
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
private fun SupplementRow(
    type: SupplementType,
    text: String,
    amount: Int,
    editable: Boolean,
    onRemoveClick: (SupplementType) -> Unit,
    onAddClick: (SupplementType) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(16.dp))

        IconButton(onClick = { onRemoveClick(type) }, enabled = editable && amount > 0) {
            Icon(painterResource(R.drawable.rounded_remove_24), contentDescription = stringResource(R.string.remove))
        }

        Text("$amount", style = MaterialTheme.typography.labelLarge)

        IconButton(onClick = { onAddClick(type) }, enabled = editable) {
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

@Preview(showBackground = true, locale = "es-ES", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
fun PreviewTaximeterDayMode() {
    PreviewTaximeter()
}

@Preview(showBackground = true, locale = "es-ES", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun PreviewTaximeterNightMode() {
    PreviewTaximeter()
}

@Composable
private fun PreviewTaximeter() {
    CodeChallengeTheme {
        Taximeter(
            time = "1m 30s",
            distance = "2.5 km",
            priceBreakdownState = PriceBreakdownState.Loaded(
                listOf(
                    PriceBreakdownItem("Total:", "5.20 €")
                )
            ),
            supplementsState = listOf(
                SupplementItemState(
                    type = SupplementType.Luggage,
                    text = "Luggage",
                    amount = 3,
                )
            ),
            isRideInProgress = false,
            {},
            {},
            { _: SupplementType -> },
            { _: SupplementType -> })
    }
}