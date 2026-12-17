package com.example.evchargemanager.ui.charging

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.evchargemanager.R
import com.example.evchargemanager.domain.model.ChargingState
import com.example.evchargemanager.domain.model.ChargingStatus
import com.example.evchargemanager.ui.charging.dialogs.ChargeLimitDialog
import com.example.evchargemanager.ui.charging.dialogs.ChargingCompletedDialog
import com.example.evchargemanager.ui.charging.dialogs.ChargingInterruptedDialog
import com.example.evchargemanager.ui.charging.dialogs.ScheduledChargingDialog
import com.example.evchargemanager.ui.charging.dialogs.StopChargingDialog
import com.example.evchargemanager.ui.theme.EvColors
import java.time.LocalTime
import kotlin.time.Duration.Companion.minutes

/**
 * Stateful entry point: owns the ViewModel, collects state, shows dialogs.
 */
@Composable
fun ChargingScreen(
    viewModel: ChargingViewModel = viewModel(factory = ChargingViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ChargingContent(
        state = state,
        onOpenDialog = viewModel::showDialog,
        onStartCharging = viewModel::onStartCharging
    )

    when (state.activeDialog) {
        ChargingDialog.ChargeLimit -> ChargeLimitDialog(
            currentLimit = state.chargeLimit,
            onConfirm = viewModel::onChargeLimitConfirmed,
            onDismissRequest = viewModel::dismissDialog
        )

        ChargingDialog.Schedule -> ScheduledChargingDialog(
            schedule = state.schedule,
            onConfirm = viewModel::onScheduleConfirmed,
            onDismissRequest = viewModel::dismissDialog
        )

        ChargingDialog.Stop -> StopChargingDialog(
            onConfirm = viewModel::onStopChargingConfirmed,
            onDismissRequest = viewModel::dismissDialog
        )

        ChargingDialog.Completed -> ChargingCompletedDialog(
            onDismissRequest = viewModel::dismissDialog
        )

        ChargingDialog.Interrupted -> ChargingInterruptedDialog(
            onRetry = viewModel::onRetryCharging,
            onDismissRequest = viewModel::dismissDialog
        )

        null -> Unit
    }
}

@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun ChargingScreenPreview() {
    ChargingContent(
        state = ChargingUiState(
            status = ChargingStatus(
                state = ChargingState.Charging,
                batteryPercent = 62f,
                powerKw = 125.0,
                energyAddedKwh = 28.0,
                timeRemaining = 34.minutes,
                estimatedRangeKm = 310,
                sessionStart = LocalTime.of(9, 50),
                sessionDuration = 34.minutes,
                averagePowerKw = 122.0
            )
        ),
        onOpenDialog = {},
        onStartCharging = {}
    )
}

/**
 * Stateless UI: only needs the state and a callback, so it can be previewed
 * and tested without a ViewModel.
 */
@Composable
fun ChargingContent(
    state: ChargingUiState,
    onOpenDialog: (ChargingDialog) -> Unit,
    onStartCharging: () -> Unit
) {
    val status = state.status
    val isCharging = status.state == ChargingState.Charging

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EvColors.ScreenBackground)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    top = 24.dp,
                    bottom = 8.dp
                )
        ) {
            // UPPER SECTION: Background image and charging information
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.57f)
            ) {
                /*
                Image(
                    painter = painterResource(id = R.drawable.car_background),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .align(Alignment.BottomEnd)
                        .offset(x = 24.dp, y = 30.dp),    // moves the car down, closer to the statistics
                    contentScale = ContentScale.Fit    // keeps the real proportions
                )*/
                Image(
                    painter = painterResource(
                        id = if (isCharging) R.drawable.car_background else R.drawable.car_background_idle
                    ),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .align(Alignment.BottomEnd)
                        .offset(x = 24.dp, y = 30.dp),
                    contentScale = ContentScale.Fit
                )

                // Charging title and button
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                        //.offset(y = (-10).dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    /*
                    Text(
                        text = "Charging",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )*/
                    Text(
                        text = status.state.title(),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isCharging) MaterialTheme.colorScheme.error else Color.Unspecified
                    )

                    Button(
                        onClick = {
                            if (isCharging) onOpenDialog(ChargingDialog.Stop) else onStartCharging()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.LightGray,
                            contentColor = Color.Black
                        )
                    ) {
                        Text(if (isCharging) "Stop Charging" else "Start Charging")
                    }
                }

                // Charging information
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 50.dp)
                ) {
                    val remaining = status.timeRemaining

                    if (status.state == ChargingState.Charging && remaining != null) {
                        Text(
                            text = "${formatDuration(remaining)} remaining",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "to reach ${state.chargeLimit}%",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray
                        )
                    } /*else {
                        Text(
                            text = status.state.label(),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }*/
                }

                Text(
                    text = "%.1f%%".format(status.batteryPercent),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start
                )
            }

            // Charging statistics
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.13f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatItem(
                    value = formatPower(status.powerKw),
                    label = "Charging Power",
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(modifier = Modifier.height(40.dp), color = Color.LightGray)

                StatItem(
                    value = "+${formatEnergy(status.energyAddedKwh)}",
                    label = "Energy Added",
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(modifier = Modifier.height(40.dp), color = Color.LightGray)
                /*
                StatItem(
                    value = status.timeRemaining?.let(::formatDuration) ?: "—",
                    label = "Time Remaining",
                    modifier = Modifier.weight(1f)
                )*/
                StatItem(
                    value = status.batteryLifeRemaining?.let(::formatDuration) ?: "—",
                    label = "Time Remaining",
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(modifier = Modifier.height(40.dp), color = Color.LightGray)

                StatItem(
                    value = "${status.estimatedRangeKm} km",
                    label = "Estimated Range",
                    modifier = Modifier.weight(1f),
                    labelTrailing = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_info),
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }

            // Bottom white sections
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.30f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // First white card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    // Charge Limit
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clickable { onOpenDialog(ChargingDialog.ChargeLimit) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_clock),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 8.dp)
                        ) {
                            Text(
                                "Charge Limit",
                                fontSize = 13.sp,
                                lineHeight = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Set the maximum charge level",
                                fontSize = 11.sp,
                                lineHeight = 13.sp,
                                color = Color.Gray
                            )
                        }

                        Text("${state.chargeLimit}%", fontSize = 13.sp, fontWeight = FontWeight.Bold)

                        Icon(
                            painter = painterResource(id = R.drawable.ic_chevron_right),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    HorizontalDivider(color = Color.LightGray)

                    // Scheduled Charging
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clickable { onOpenDialog(ChargingDialog.Schedule) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_calendar),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 8.dp)
                        ) {
                            Text(
                                "Scheduled Charging",
                                fontSize = 13.sp,
                                lineHeight = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Charge during off-peak hours",
                                fontSize = 11.sp,
                                lineHeight = 13.sp,
                                color = Color.Gray
                            )
                        }

                        Text(state.schedule.summary(), fontSize = 13.sp, fontWeight = FontWeight.Bold)

                        Icon(
                            painter = painterResource(id = R.drawable.ic_chevron_right),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Second white card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_trend),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )

                        Text(
                            "Charging Session",
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 8.dp),
                            fontSize = 13.sp,
                            lineHeight = 15.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Icon(
                            painter = painterResource(id = R.drawable.ic_chevron_right),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    HorizontalDivider(color = Color.LightGray)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SessionDetail("Session Started", status.sessionStart?.let(::formatTime) ?: "—")
                        SessionDetail("Duration", formatDuration(status.sessionDuration))
                        SessionDetail("Energy Added", formatEnergy(status.energyAddedKwh))
                        SessionDetail("Average Power", formatPower(status.averagePowerKw))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatItem(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    labelTrailing: @Composable (() -> Unit)? = null
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = value,
            fontSize = 16.sp,
            lineHeight = 18.sp,
            color = Color.Black,
            fontWeight = FontWeight.Bold
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(label, fontSize = 12.sp, lineHeight = 14.sp, color = Color.Gray)
            labelTrailing?.invoke()
        }
    }
}

@Composable
fun SessionDetail(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.Gray, fontSize = 12.sp, lineHeight = 14.sp)
        Text(value, color = Color.Gray, fontSize = 12.sp, lineHeight = 14.sp)
    }
}

private fun ChargingState.title(): String = when (this) {
    ChargingState.Charging -> "Charging"
    ChargingState.Idle -> "Ready to charge"
    ChargingState.Completed -> "Charging completed"
    ChargingState.Interrupted -> "Charging interrupted"
}