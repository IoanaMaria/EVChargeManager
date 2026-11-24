package com.example.evchargemanager.ui.charging.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evchargemanager.ui.components.DialogButtonRow
import com.example.evchargemanager.ui.components.DialogHeader
import com.example.evchargemanager.ui.components.DialogInfoRow
import com.example.evchargemanager.ui.components.DialogSection
import com.example.evchargemanager.ui.components.EvDialog
import com.example.evchargemanager.ui.components.EvDialogSurface
import com.example.evchargemanager.ui.theme.EvColors

@Preview(showBackground = true, widthDp = 1100, heightDp = 850)
@Composable
fun ScheduledChargingDialogPreview() {
    ScheduledChargingDialogContent(
        onDismissRequest = {}
    )
}

@Composable
fun ScheduledChargingDialog(
    onDismissRequest: () -> Unit
) {
    EvDialog(onDismissRequest = onDismissRequest) {
        ScheduledChargingDialogContent(
            onDismissRequest = onDismissRequest
        )
    }
}

@Composable
private fun ScheduledChargingDialogContent(
    onDismissRequest: () -> Unit
) {
    // The only interactive state in this dialog
    var scheduleEnabled by remember { mutableStateOf(true) }

    // Same width and max height as the Charge Limit dialog.
    EvDialogSurface(
        widthFraction = 0.55f,
        maxHeight = 400.dp,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
    ) {
        DialogHeader(
            title = "Scheduled Charging",
            onClose = onDismissRequest
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = "Schedule when your vehicle starts charging. Charging will begin\n" +
                    "at the selected time when plugged in.",
            color = EvColors.TextSecondary,
            fontSize = 11.sp,
            lineHeight = 13.sp
        )

        Spacer(Modifier.height(10.dp))

        // Scheduled Charging toggle
        DialogSection {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Scheduled Charging",
                    modifier = Modifier.weight(1f),
                    color = EvColors.TextPrimary,
                    fontSize = 13.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Medium
                )

                CompositionLocalProvider(
                    LocalMinimumInteractiveComponentSize provides Dp.Unspecified
                ) {
                    Switch(
                        modifier = Modifier.scale(0.8f),
                        checked = scheduleEnabled,
                        onCheckedChange = { scheduleEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = EvColors.ChargingGreen,
                            checkedBorderColor = EvColors.ChargingGreen,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = EvColors.SwitchOffTrack,
                            uncheckedBorderColor = EvColors.SwitchOffTrack
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Time and repeat section (UI only)
        DialogSection(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Start Charging At",
                    modifier = Modifier.weight(1f),
                    color = EvColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )

                StaticTimeField("11")

                Text(
                    text = ":",
                    modifier = Modifier.padding(horizontal = 4.dp),
                    fontSize = 15.sp,
                    color = EvColors.TextPrimary
                )

                StaticTimeField("00")

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "PM",
                    modifier = Modifier
                        .background(EvColors.FieldGrey, RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                    fontSize = 13.sp,
                    color = EvColors.TextPrimary
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Repeat",
                color = EvColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    .forEachIndexed { index, day ->

                        val selected = index < 5

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(26.dp)
                                .background(
                                    color = if (selected) EvColors.ChargingGreen else EvColors.FieldGrey,
                                    shape = RoundedCornerShape(50)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day,
                                color = if (selected) Color.White else EvColors.TextSecondary,
                                fontSize = 12.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
            }
        }

        Spacer(Modifier.height(8.dp))

        HorizontalDivider(color = EvColors.Divider)

        Spacer(Modifier.height(8.dp))

        // Good to know section
        DialogInfoRow(
            title = "Good to know",
            text = "Your vehicle will only start charging at the scheduled time when\n" +
                    "plugged in. You can still charge manually at any time.",
            iconSize = 14.dp
        )

        // Minimum gap, then any leftover height goes here so the buttons sit at the bottom
        Spacer(Modifier.height(10.dp))
        Spacer(Modifier.weight(1f))

        // Footer buttons
        DialogButtonRow(
            secondaryText = "Cancel",
            onSecondaryClick = onDismissRequest,
            primaryText = "Save",
            onPrimaryClick = { /* TODO: save the schedule */ }
        )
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
            color = EvColors.TextSecondary,
            fontSize = 14.sp,
            lineHeight = 10.sp
        )

        Text(
            text = value,
            modifier = Modifier
                .background(EvColors.FieldGrey, RoundedCornerShape(5.dp))
                .padding(horizontal = 11.dp, vertical = 2.dp),
            color = EvColors.TextPrimary,
            fontSize = 15.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Medium
        )

        Text(
            text = "⌄",
            color = EvColors.TextSecondary,
            fontSize = 14.sp,
            lineHeight = 10.sp
        )
    }
}
