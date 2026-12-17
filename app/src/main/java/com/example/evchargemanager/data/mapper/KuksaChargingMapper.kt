package com.example.evchargemanager.data.mapper

import com.example.evchargemanager.domain.model.ChargingState
import com.example.evchargemanager.domain.model.ChargingStatus
import com.example.evchargemanager.kuksa.dto.KuksaChargingReading
import java.time.LocalTime
import kotlin.math.roundToInt
import kotlin.time.Duration
import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.kuksa.dto.KuksaValue
import java.time.DayOfWeek

// KUKSA units to app units.
private const val WATTS_PER_KILOWATT = 1_000.0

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
    val powerKw = if (charging) (powerW ?: 0.0).coerceAtLeast(0.0) / WATTS_PER_KILOWATT else 0.0
    val rangeKm = KuksaBatteryCalculator.rangeKm(currentEnergyKwh, consumptionKwhPer100Km)

    return ChargingStatus(
        state = chargingState,
        batteryPercent = KuksaBatteryCalculator.percent(currentEnergyKwh, netCapacityKwh),
        powerKw = powerKw,
        timeRemaining = if (charging) {
            KuksaBatteryCalculator.timeToLimit(
                energyKwh = currentEnergyKwh,
                capacityKwh = netCapacityKwh,
                limitPercent = chargeLimitPercent ?: DEFAULT_CHARGE_LIMIT_PERCENT.toDouble(),
                powerKw = powerKw
            )
        } else {
            null
        },
        estimatedRangeKm = rangeKm,
        batteryLifeRemaining = KuksaBatteryCalculator.usageTime(rangeKm),
        // The session values are worked out in the repository (KuksaPowerSessionTracker).
        energyAddedKwh = 0.0,
        sessionStart = null,
        sessionDuration = Duration.ZERO,
        averagePowerKw = 0.0
    )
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