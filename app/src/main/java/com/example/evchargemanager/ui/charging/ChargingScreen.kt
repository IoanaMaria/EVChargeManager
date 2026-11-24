package com.example.evchargemanager.ui.charging

import androidx.compose.ui.Modifier
import com.example.evchargemanager.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.background
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.evchargemanager.ui.charging.dialogs.ScheduledChargingDialog
import com.example.evchargemanager.ui.charging.dialogs.ChargeLimitDialog
import com.example.evchargemanager.ui.charging.dialogs.StopChargingDialog
import com.example.evchargemanager.ui.charging.dialogs.ChargingCompletedDialog
import com.example.evchargemanager.ui.charging.dialogs.ChargingInterruptedDialog
import com.example.evchargemanager.ui.charging.ChargingViewModel
import com.example.evchargemanager.ui.theme.EvColors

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
        onOpenDialog = viewModel::showDialog
    )

    when (state.activeDialog) {
        ChargingDialog.ChargeLimit -> ChargeLimitDialog(
            currentLimit = state.chargeLimit,
            onConfirm = viewModel::onChargeLimitConfirmed,
            onDismissRequest = viewModel::dismissDialog
        )

        ChargingDialog.Schedule -> ScheduledChargingDialog(
            onDismissRequest = viewModel::dismissDialog
        )

        ChargingDialog.Stop -> StopChargingDialog(
            onDismissRequest = viewModel::dismissDialog
        )

        ChargingDialog.Completed -> ChargingCompletedDialog(
            onDismissRequest = viewModel::dismissDialog
        )

        ChargingDialog.Interrupted -> ChargingInterruptedDialog(
            onDismissRequest = viewModel::dismissDialog
        )

        null -> Unit
    }
}

@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun ChargingScreenPreview() {
    ChargingContent(
        state = ChargingUiState(),
        onOpenDialog = {}
    )
}

/**
 * Stateless UI: only needs the state and a callback, so it can be previewed
 * and tested without a ViewModel.
 */
@Composable
fun ChargingContent(
    state: ChargingUiState,
    onOpenDialog: (ChargingDialog) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EvColors.ScreenBackground)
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

                // Car image only in this section
                Image(
                    painter = painterResource(id = R.drawable.car_background),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(190.dp)
                        .offset(x = 100.dp)
                        .align(Alignment.BottomCenter),
                    contentScale = ContentScale.FillBounds
                )

                // Charging title and button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-10).dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Charging",
                        modifier = Modifier
                            .clickable { onOpenDialog(ChargingDialog.Interrupted) },
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = { onOpenDialog(ChargingDialog.Stop) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.LightGray,
                            contentColor = Color.Black
                        )
                    ) {
                        Text("Stop Charging")
                    }
                }

                // Charging information
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 50.dp)
                ) {
                    Text(
                        text = "34 min remaining",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "to reach ${state.chargeLimit}%",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )
                }

                Text(
                    text = "62%",
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                        .offset(x = 40.dp)
                        .clickable { onOpenDialog(ChargingDialog.Completed) },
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
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("125 kW", fontSize = 16.sp, lineHeight = 18.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    Text("Charging Power", fontSize = 12.sp, lineHeight = 14.sp, color = Color.Gray)
                }
                VerticalDivider(
                    modifier = Modifier.height(40.dp),
                    color = Color.LightGray
                )

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("+28 kWh", fontSize = 16.sp, lineHeight = 18.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    Text("Energy Added", fontSize = 12.sp, lineHeight = 14.sp, color = Color.Gray)
                }
                VerticalDivider(
                    modifier = Modifier.height(40.dp),
                    color = Color.LightGray
                )

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("34 min", fontSize = 16.sp, lineHeight = 18.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    Text("Time Remaining", fontSize = 12.sp, lineHeight = 14.sp, color = Color.Gray)
                }
                VerticalDivider(
                    modifier = Modifier.height(40.dp),
                    color = Color.LightGray
                )

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("310 km", fontSize = 16.sp, lineHeight = 18.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Estimated Range", fontSize = 12.sp, lineHeight = 14.sp, color = Color.Gray)
                        Icon(
                            painter = painterResource(id = R.drawable.ic_info),
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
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
                            .height(55.dp)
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
                            .height(55.dp)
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

                        Text("Off", fontSize = 13.sp, fontWeight = FontWeight.Bold)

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
                            .height(35.dp),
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
                        modifier = Modifier.padding(top = 2.dp, bottom = 1.dp),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        SessionDetail("Session Started", "9:50 AM")
                        SessionDetail("Duration", "34 min")
                        SessionDetail("Energy Added", "28 kWh")
                        SessionDetail("Average Power", "122 kW")
                    }
                }
            }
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
        Text(label, color = Color.Gray, fontSize = 11.sp, lineHeight = 13.sp)
        Text(value, color = Color.Gray, fontSize = 11.sp, lineHeight = 13.sp)
    }
}