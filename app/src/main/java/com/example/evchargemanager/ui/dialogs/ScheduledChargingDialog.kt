
package com.example.evchargemanager.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import com.example.evchargemanager.R
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.ui.unit.Dp

private val ChargingGreen = Color(0xFF00A94F)
private val DialogText = Color(0xFF111318)
private val SecondaryText = Color(0xFF626B7B)
private val SoftGrey = Color(0xFFE0E3E9)
private val FieldGrey = Color(0xFFE1E4EA)


@Preview(showBackground = true)
@Composable
fun ScheduledChargingDialogPreview() {
    ScheduledChargingDialog(
        onDismissRequest = {}
    )
}
@Composable
fun ScheduledChargingDialog(
    onDismissRequest: () -> Unit
) {
    // The only interactive state in this dialog
    var scheduleEnabled by remember { mutableStateOf(true) }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .widthIn(max = 450.dp)
                    .heightIn(max = 400.dp),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFF0F1F6),
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 18.dp,
                    vertical = 6.dp
                )
            ) {
                // Title and close button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                ) {
                    Text(
                        text = "Scheduled Charging",
                        modifier = Modifier.align(Alignment.Center),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DialogText
                    )

                    Text(
                        text = "×",
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .clickable { onDismissRequest() },
                        fontSize = 28.sp,
                        color = DialogText
                    )
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "Schedule when your vehicle starts charging. Charging will begin\n" +
                            "at the selected time when plugged in.",
                    color = SecondaryText,
                    fontSize = 11.sp,
                    lineHeight = 13.sp
                )

                Spacer(Modifier.height(4.dp))

                // Scheduled Charging toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color(0xFFF8F8FB),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 0.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Scheduled Charging",
                        modifier = Modifier.weight(1f),
                        color = DialogText,
                        fontSize = 13.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                        Switch(
                            modifier = Modifier.scale(0.8f),
                            checked = scheduleEnabled,
                            onCheckedChange = {
                                scheduleEnabled = it
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = ChargingGreen,
                                checkedBorderColor = ChargingGreen,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color(0xFF9DA3AE),
                                uncheckedBorderColor = Color(0xFF9DA3AE)
                            )
                        )
                    }
                }

                Spacer(Modifier.height(3.dp))

                // Time and repeat section (UI only)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color(0xFFF5F6FA),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Start Charging At",
                            modifier = Modifier.weight(1f),
                            color = DialogText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )

                        StaticTimeField("11")

                        Text(
                            ":",
                            modifier = Modifier.padding(horizontal = 4.dp),
                            fontSize = 15.sp,
                            color = DialogText
                        )

                        StaticTimeField("00")

                        Spacer(Modifier.width(8.dp))

                        Text(
                            text = "PM",
                            modifier = Modifier
                                .background(
                                    FieldGrey,
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(
                                    horizontal = 10.dp,
                                    vertical = 3.dp
                                ),
                            fontSize = 13.sp,
                            color = DialogText
                        )
                    }

                    Spacer(Modifier.height(3.dp))

                    Text(
                        text = "Repeat",
                        color = DialogText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(Modifier.height(2.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        listOf(
                            "Mon", "Tue", "Wed", "Thu",
                            "Fri", "Sat", "Sun"
                        ).forEachIndexed { index, day ->

                            val selected = index < 5

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(20.dp)
                                    .background(
                                        color = if (selected)
                                            ChargingGreen
                                        else
                                            SoftGrey,
                                        shape = RoundedCornerShape(50)
                                    )
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day,
                                    color = if (selected)
                                        Color.White
                                    else
                                        SecondaryText,
                                    fontSize = 12.sp,
                                    lineHeight = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(3.dp))

                HorizontalDivider(
                    color = Color(0xFFD8DCE4)
                )

                Spacer(Modifier.height(4.dp))

                // Good to know section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {

                    Icon(
                        painter = painterResource(id = R.drawable.ic_info),
                        contentDescription = null,
                        tint = SecondaryText,
                        modifier = Modifier.size(14.dp)
                    )

                    Spacer(Modifier.width(9.dp))

                    Column {
                        Text(
                            text = "Good to know",
                            color = DialogText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "Your vehicle will only start charging at the scheduled time when\n" +
                                    "plugged in. You can still charge manually at any time.",
                            color = SecondaryText,
                            fontSize = 10.sp,
                            lineHeight = 12.sp
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Footer buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(
                        onClick = onDismissRequest,
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.textButtonColors(
                            containerColor = Color(0xFFDDE0E6),
                            contentColor = DialogText
                        )
                    ) {
                        Text(
                            text = "Cancel",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Button(
                        onClick = { },
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF08090C),
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Save",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

// Reusable visual time field (not interactive)
@Composable
private fun StaticTimeField(value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "⌃",
            color = SecondaryText,
            fontSize = 14.sp,
            lineHeight = 10.sp
        )

        Text(
            text = value,
            modifier = Modifier
                .background(
                    FieldGrey,
                    RoundedCornerShape(5.dp)
                )
                .padding(
                    horizontal = 11.dp,
                    vertical = 2.dp
                ),
            color = DialogText,
            fontSize = 15.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Medium
        )

        Text(
            text = "⌄",
            color = SecondaryText,
            fontSize = 14.sp,
            lineHeight = 10.sp
        )
    }
}
