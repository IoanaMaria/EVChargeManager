package com.example.evchargemanager.ui.charging.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evchargemanager.R
import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.ui.components.DialogButtonRow
import com.example.evchargemanager.ui.components.DialogHeader
import com.example.evchargemanager.ui.components.DialogInfoRow
import com.example.evchargemanager.ui.components.DialogSection
import com.example.evchargemanager.ui.components.EvDialog
import com.example.evchargemanager.ui.components.EvDialogSurface
import com.example.evchargemanager.ui.theme.EvColors
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.TextStyle as DayTextStyle
import java.util.Locale
import androidx.compose.foundation.layout.size

/** How many minutes the minute arrows move per tap. */
private const val MinuteStep = 5

@Preview(showBackground = true, widthDp = 1100, heightDp = 850)
@Composable
fun ScheduledChargingDialogPreview() {
    ScheduledChargingDialogContent(
        schedule = ChargeSchedule.Default.copy(enabled = true),
        onConfirm = {},
        onDismissRequest = {}
    )
}

@Composable
fun ScheduledChargingDialog(
    schedule: ChargeSchedule,
    onConfirm: (ChargeSchedule) -> Unit,
    onDismissRequest: () -> Unit
) {
    EvDialog(onDismissRequest = onDismissRequest) {
        ScheduledChargingDialogContent(
            schedule = schedule,
            onConfirm = onConfirm,
            onDismissRequest = onDismissRequest
        )
    }
}

@Composable
private fun ScheduledChargingDialogContent(
    schedule: ChargeSchedule,
    onConfirm: (ChargeSchedule) -> Unit,
    onDismissRequest: () -> Unit
) {
    // The user's edits; only sent out when Save is pressed.
    var draft by remember(schedule) { mutableStateOf(schedule) }

    val time = draft.startTime
    val hour12 = time.hour12()
    val minute = time.minute
    val isPm = time.hour >= 12
    val controlsEnabled = draft.enabled
    // A schedule with no days would never start, so Save needs at least one day.
    val canSave = !draft.enabled || draft.days.isNotEmpty()

    fun setTime(
        newHour12: Int = hour12,
        newMinute: Int = minute,
        newPm: Boolean = isPm
    ) {
        draft = draft.copy(startTime = timeOf(newHour12, newMinute, newPm))
    }

    // Same width and max height as the Charge Limit dialog.
    EvDialogSurface(
        widthFraction = 0.55f,
        maxHeight = 500.dp,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
    ) {
        DialogHeader(
            title = "Scheduled Charging",
            onClose = onDismissRequest
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Schedule when your vehicle starts charging. Charging will begin\n" +
                    "at the selected time when plugged in.",
            color = EvColors.TextSecondary,
            fontSize = 11.sp,
            lineHeight = 13.sp
        )

        Spacer(Modifier.height(18.dp))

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
                        checked = draft.enabled,
                        onCheckedChange = { draft = draft.copy(enabled = it) },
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

        Spacer(Modifier.height(14.dp))

        // Time and repeat section; dimmed and inactive while the schedule is off
        DialogSection(
            modifier = Modifier.alpha(if (controlsEnabled) 1f else 0.4f),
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

                TimeField(
                    value = hour12.twoDigits(),
                    label = "hour",
                    enabled = controlsEnabled,
                    onIncrement = { setTime(newHour12 = if (hour12 == 12) 1 else hour12 + 1) },
                    onDecrement = { setTime(newHour12 = if (hour12 == 1) 12 else hour12 - 1) }
                )

                Text(
                    text = ":",
                    modifier = Modifier.padding(horizontal = 4.dp),
                    fontSize = 15.sp,
                    color = EvColors.TextPrimary
                )

                TimeField(
                    value = minute.twoDigits(),
                    label = "minute",
                    enabled = controlsEnabled,
                    onIncrement = { setTime(newMinute = (minute + MinuteStep) % 60) },
                    onDecrement = { setTime(newMinute = (minute - MinuteStep + 60) % 60) }
                )

                Spacer(Modifier.width(8.dp))

                // AM / PM toggle
                Text(
                    text = if (isPm) "PM" else "AM",
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(EvColors.FieldGrey)
                        .clickable(enabled = controlsEnabled) { setTime(newPm = !isPm) }
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                    fontSize = 13.sp,
                    color = EvColors.TextPrimary
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Repeat",
                color = EvColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                DayOfWeek.values().forEach { day ->
                    val selected = day in draft.days

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) EvColors.ChargingGreen else EvColors.FieldGrey)
                            .clickable(enabled = controlsEnabled) {
                                draft = draft.copy(
                                    days = if (selected) draft.days - day else draft.days + day
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day.getDisplayName(DayTextStyle.SHORT, Locale.getDefault()),
                            color = if (selected) Color.White else EvColors.TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        HorizontalDivider(color = EvColors.Divider)

        Spacer(Modifier.height(14.dp))

        // Good to know section
        DialogInfoRow(
            title = "Good to know",
            text = "Your vehicle will only start charging at the scheduled time when\n" +
                    "plugged in. You can still charge manually at any time.",
            iconSize = 14.dp
        )

        // Minimum gap, then any leftover height goes here so the buttons sit at the bottom
        Spacer(Modifier.height(14.dp))
        Spacer(Modifier.weight(1f))

        // Footer buttons
        DialogButtonRow(
            secondaryText = "Cancel",
            onSecondaryClick = onDismissRequest,
            primaryText = "Save",
            onPrimaryClick = { onConfirm(draft) },
            primaryEnabled = canSave
        )
    }
}

/** Number box with an up arrow above and a down arrow below. */
@Composable
private fun TimeField(
    value: String,
    label: String,
    enabled: Boolean,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TimeArrow(up = true, label = "Increase $label", enabled = enabled, onClick = onIncrement)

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

        TimeArrow(up = false, label = "Decrease $label", enabled = enabled, onClick = onDecrement)
    }
}

/** Chevron button: small icon, 44 x 18dp tap area, announced as a button by screen readers. */
@Composable
private fun TimeArrow(
    up: Boolean,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(44.dp)
            .height(18.dp)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClickLabel = label,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // Reuses the existing right chevron, rotated to point up or down
        Icon(
            painter = painterResource(id = R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = EvColors.TextSecondary,
            modifier = Modifier
                .size(14.dp)
                .rotate(if (up) -90f else 90f)
        )
    }
}

// 12-hour clock helpers (the domain model stores a 24-hour LocalTime)
private fun LocalTime.hour12(): Int = if (hour % 12 == 0) 12 else hour % 12

private fun timeOf(hour12: Int, minute: Int, pm: Boolean): LocalTime =
    LocalTime.of((hour12 % 12) + if (pm) 12 else 0, minute)

private fun Int.twoDigits(): String = toString().padStart(2, '0')
