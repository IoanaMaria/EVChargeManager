package com.example.evchargemanager.data.mapper

import com.example.evchargemanager.domain.model.ChargingState
import com.example.evchargemanager.domain.model.ChargingStatus
import com.example.evchargemanager.kuksa.dto.KuksaChargingReading
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.kuksa.dto.KuksaValue
import java.time.DayOfWeek

// KUKSA units to app units.
private const val WATTS_PER_KILOWATT = 1_000.0
private const val METERS_PER_KILOMETER = 1_000.0

private fun String?.toChargingStateOrNull(): ChargingState? = when (this?.uppercase()) {
    "IDLE" -> ChargingState.Idle
    "CHARGING" -> ChargingState.Charging
    "COMPLETED" -> ChargingState.Completed
    "INTERRUPTED" -> ChargingState.Interrupted
    else -> null
}

fun KuksaChargingReading.toChargingStatus(): ChargingStatus {
    // The custom State signal wins. Without it, the standard IsCharging flag decides.
    val chargingState = state.toChargingStateOrNull()
        ?: if (isCharging == true) ChargingState.Charging else ChargingState.Idle
    val charging = chargingState == ChargingState.Charging

    val seconds = timeToCompleteSeconds
    val timeRemaining = if (charging && seconds != null && seconds > 0) {
        seconds.toLong().seconds
    } else {
        null
    }

    return ChargingStatus(
        state = chargingState,
        batteryPercent = (stateOfChargePercent ?: 0.0).toFloat().coerceIn(0f, 100f),
        // Positive power means charging; anything else is shown as 0.
        powerKw = if (charging) (powerW ?: 0.0).coerceAtLeast(0.0) / WATTS_PER_KILOWATT else 0.0,
        energyAddedKwh = sessionEnergyKwh ?: 0.0,
        timeRemaining = timeRemaining,
        estimatedRangeKm = ((rangeMeters ?: 0.0) / METERS_PER_KILOMETER).roundToInt(),
        sessionStart = sessionStartedAt.toLocalTimeOrNull(),
        sessionDuration = sessionDurationSeconds?.toLong()?.seconds ?: Duration.ZERO,
        averagePowerKw = sessionAveragePowerKw ?: 0.0
    )
}

/** KUKSA sends the session start as ISO 8601 in UTC; the screen shows local time. */
private fun String?.toLocalTimeOrNull(): LocalTime? {
    if (isNullOrBlank()) return null
    return runCatching { Instant.parse(this).atZone(ZoneId.systemDefault()).toLocalTime() }.getOrNull()
}

/** The charge limit arrives as a number; the app works with whole percents. */
fun Double?.toChargeLimit(default: Int): Int =
    this?.roundToInt()?.coerceIn(0, 100) ?: default

/** Order of [this]: Enabled, StartTime, Days. Anything missing or invalid falls back to the default. */
fun List<KuksaValue>.toChargeSchedule(): ChargeSchedule {
    val default = ChargeSchedule.Default
    val enabled = (getOrNull(0) as? KuksaValue.BooleanValue)?.value
    val startTime = (getOrNull(1) as? KuksaValue.Text)?.value
        ?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
    val days = (getOrNull(2) as? KuksaValue.TextList)?.value
        ?.mapNotNull { runCatching { DayOfWeek.valueOf(it.uppercase()) }.getOrNull() }
        ?.toSet()

    return ChargeSchedule(
        enabled = enabled ?: default.enabled,
        startTime = startTime ?: default.startTime,
        days = days ?: default.days
    )
}