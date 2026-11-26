package com.example.evchargemanager.ui.charging

import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.model.ChargingState
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.math.roundToInt
import kotlin.time.Duration

// Turns domain values into display text. Only the UI layer uses these.

fun formatPower(kw: Double): String = "${kw.roundToInt()} kW"

fun formatEnergy(kwh: Double): String = "${kwh.roundToInt()} kWh"

fun formatDuration(duration: Duration): String {
    val totalMinutes = duration.inWholeMinutes
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) "$hours h $minutes min" else "$minutes min"
}

fun formatTime(time: LocalTime): String =
    time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))

fun ChargingState.label(): String = when (this) {
    ChargingState.Idle -> "Not charging"
    ChargingState.Charging -> "Charging"
    ChargingState.Completed -> "Charging completed"
    ChargingState.Interrupted -> "Charging interrupted"
}

/** Text shown on the right of the "Scheduled Charging" row. */
fun ChargeSchedule.summary(): String =
    if (enabled) formatTime(startTime) else "Off"
