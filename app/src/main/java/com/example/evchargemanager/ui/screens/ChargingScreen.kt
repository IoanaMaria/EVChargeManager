package com.example.evchargemanager.ui.screens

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
import com.example.evchargemanager.repository.EVChargingRepository
import com.example.evchargemanager.ui.dialogs.ScheduledChargingDialog
import com.example.evchargemanager.ui.dialogs.ChargeLimitDialog
import com.example.evchargemanager.ui.dialogs.StopChargingDialog
import com.example.evchargemanager.ui.dialogs.ChargingCompletedDialog
import com.example.evchargemanager.ui.dialogs.ChargingInterruptedDialog
import com.example.evchargemanager.viewmodel.EVChargingViewModel

@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun ChargingScreenPreview() {
    ChargingScreen(viewModel = EVChargingViewModel(EVChargingRepository()))
}
@Composable
fun ChargingScreen(
    viewModel: EVChargingViewModel
) {

    var showScheduledDialog by remember {
        mutableStateOf(false)
    }

    var showChargeLimitDialog by remember {
        mutableStateOf(false)
    }

    var showStopChargingDialog by remember {
        mutableStateOf(false)
    }

    var showChargingCompletedDialog by remember {
        mutableStateOf(false)
    }

    var showChargingInterruptedDialog by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE9EDF2))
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
                        //.offset(x = 160.dp)
                        //.width(300.dp)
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
                            .clickable {
                                showChargingInterruptedDialog = true
                            },
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = { showStopChargingDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.LightGray,
                            contentColor = Color.Black
                        )
                    ) {
                        Text("Stop Charging")
                    }
                }

                //Charging information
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
                        text = "to reach 80%",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )
                }

                Text(
                    text = "62%",
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                        .offset(40.dp)
                        .clickable {
                            showChargingCompletedDialog = true
                        },
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start
                )
            }

            //charging statistics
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
                ){
                    Text("125 kW", fontSize = 16.sp, lineHeight = 18.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    Text("Charging Power",  fontSize = 12.sp, lineHeight = 14.sp, color = Color.Gray)
                }
                VerticalDivider(
                    modifier = Modifier.height(40.dp),
                    color = Color.LightGray
                )

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ){
                    Text("+28 kWh", fontSize = 16.sp, lineHeight = 18.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    Text("Energy Added",  fontSize = 12.sp, lineHeight = 14.sp, color = Color.Gray)
                }
                VerticalDivider(
                    modifier = Modifier.height(40.dp),
                    color = Color.LightGray
                )

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ){
                    Text("34 min", fontSize = 16.sp, lineHeight = 18.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    Text("Time Remaining",  fontSize = 12.sp, lineHeight = 14.sp, color = Color.Gray)
                }
                VerticalDivider(
                    modifier = Modifier.height(40.dp),
                    color = Color.LightGray
                )

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ){
                    Text("310 km", fontSize = 16.sp, lineHeight = 18.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ){
                        Text("Estimated Range",  fontSize = 12.sp, lineHeight = 14.sp, color = Color.Gray)
                        Icon(
                            painter = painterResource(id = R.drawable.ic_info),
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            //bottom white sections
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
                            .clickable {
                                showChargeLimitDialog = true
                            },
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

                        Text("${viewModel.chargingLimit}%", fontSize = 13.sp, fontWeight = FontWeight.Bold)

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
                            .clickable {
                            showScheduledDialog = true
                            },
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
                        //Text("›", fontSize = 24.sp, color = Color.Gray)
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
                        //Text("⌁", fontSize = 26.sp)
                        Icon(
                            //painter = painterResource(id = R.drawable.ic_calendar),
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

                        //Text("›", fontSize = 24.sp, color = Color.Gray)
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

    if (showScheduledDialog) {
        ScheduledChargingDialog(
            onDismissRequest = {
                showScheduledDialog = false
            }
        )
    }

    if (showChargeLimitDialog) {
        ChargeLimitDialog(
            currentLimit = viewModel.chargingLimit,
            onConfirm = { newLimit ->
                viewModel.updateChargingLimit(newLimit)
                showChargeLimitDialog = false
            },
            onDismissRequest = {
                showChargeLimitDialog = false
            }
        )
    }

    if (showStopChargingDialog) {
        StopChargingDialog(
            onDismissRequest = {
                showStopChargingDialog = false
            }
        )
    }

    if (showChargingCompletedDialog) {
        ChargingCompletedDialog(
            onDismissRequest = {
                showChargingCompletedDialog = false
            }
        )
    }

    if (showChargingInterruptedDialog) {
        ChargingInterruptedDialog(
            onDismissRequest = {
                showChargingInterruptedDialog = false
            }
        )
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