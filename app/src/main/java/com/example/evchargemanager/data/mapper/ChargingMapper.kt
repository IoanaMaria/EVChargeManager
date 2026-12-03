package com.example.evchargemanager.data.mapper

import com.example.evchargemanager.car.dto.CarChargeState
import com.example.evchargemanager.car.dto.CarChargingReading
import com.example.evchargemanager.data.cache.ChargeSessionInfo
import com.example.evchargemanager.domain.model.ChargingState
import com.example.evchargemanager.domain.model.ChargingStatus
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.seconds

// Car units to app units. The only place where this conversion happens.
private const val MILLIWATTS_PER_KILOWATT = 1_000_000.0
private const val METERS_PER_KILOMETER = 1_000f

fun CarChargeState.toChargingState(): ChargingState = when (this) {
    CarChargeState.Charging -> ChargingState.Charging
    CarChargeState.FullyCharged -> ChargingState.Completed
    CarChargeState.Error -> ChargingState.Interrupted
    CarChargeState.NotCharging, CarChargeState.Unknown -> ChargingState.Idle
}

/** [session] holds the values the car does not report; see ChargeSessionTracker. */
fun CarChargingReading.toChargingStatus(session: ChargeSessionInfo): ChargingStatus {
    val state = chargeState.toChargingState()
    val isCharging = state == ChargingState.Charging

    val level = batteryLevelWh
    val capacity = batteryCapacityWh
    val percent = if (level != null && capacity != null && capacity > 0f) {
        ((level / capacity) * 100f).roundToInt().coerceIn(0, 100)
    } else {
        0
    }

    // Positive charge rate means charging; a negative value (discharging) is shown as 0.
    val powerKw = if (isCharging) {
        (chargeRateMw ?: 0f).coerceAtLeast(0f) / MILLIWATTS_PER_KILOWATT
    } else {
        0.0
    }

    // Some cars report 0 when they do not know the time yet.
    val seconds = timeRemainingSeconds
    val timeRemaining = if (isCharging && seconds != null && seconds > 0) seconds.seconds else null

    val rangeKm = rangeRemainingMeters?.let { (it / METERS_PER_KILOMETER).roundToInt() } ?: 0

    return ChargingStatus(
        state = state,
        batteryPercent = percent,
        powerKw = powerKw,
        energyAddedKwh = session.energyAddedKwh,
        timeRemaining = timeRemaining,
        estimatedRangeKm = rangeKm,
        sessionStart = session.startedAt,
        sessionDuration = session.duration,
        averagePowerKw = session.averagePowerKw
    )
}

/** The car reports a percentage as a float; the app works with whole percents. */
fun Float?.toChargeLimit(default: Int): Int =
    this?.roundToInt()?.coerceIn(0, 100) ?: default
