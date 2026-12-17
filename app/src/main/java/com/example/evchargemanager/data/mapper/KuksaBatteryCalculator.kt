package com.example.evchargemanager.data.mapper

import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/** Used when the vehicle has not published a charge limit yet. */
const val DEFAULT_CHARGE_LIMIT_PERCENT = 80

/**
 * Battery values the app works out itself. Missing inputs give 0 (or null for the time).
 * Assumes CurrentPower is the power flowing into the battery, and ignores the slowdown
 * that real chargers have near full.
 */
object KuksaBatteryCalculator {

    fun percent(energyKwh: Double?, capacityKwh: Double?): Float {
        if (energyKwh == null || capacityKwh == null || capacityKwh <= 0.0) return 0f
        return (energyKwh / capacityKwh * 100.0).toFloat().coerceIn(0f, 100f)
    }

    fun rangeKm(energyKwh: Double?, consumptionKwhPer100Km: Double?): Int {
        if (energyKwh == null || consumptionKwhPer100Km == null || consumptionKwhPer100Km <= 0.0) return 0
        return (energyKwh / consumptionKwhPer100Km * 100.0).roundToInt().coerceAtLeast(0)
    }

    /** Time until the battery holds [limitPercent] of its capacity, or null if it can't be worked out. */
    fun timeToLimit(
        energyKwh: Double?,
        capacityKwh: Double?,
        limitPercent: Double,
        powerKw: Double
    ): Duration? {
        if (energyKwh == null || capacityKwh == null || capacityKwh <= 0.0 || powerKw <= 0.0) return null
        val missingKwh = capacityKwh * limitPercent / 100.0 - energyKwh
        if (missingKwh <= 0.0) return null
        return (missingKwh / powerKw * 3_600_000.0).toLong().milliseconds
    }

    /** Assumed average speed for the usage-time estimate, in km/h. There is no speed signal yet. */
    private const val ASSUMED_AVERAGE_SPEED_KMH = 50.0

    /** How long the battery lasts at the assumed average speed, or null when there is no range. */
    fun usageTime(rangeKm: Int): Duration? {
        if (rangeKm <= 0) return null
        return (rangeKm / ASSUMED_AVERAGE_SPEED_KMH * 3_600_000.0).toLong().milliseconds
    }
}

/** What the app publishes back to the databroker. A null means "not known, don't publish". */
data class KuksaBatteryOutputs(
    val percent: Float?,
    val rangeMeters: Int?,
    val timeToCompleteSeconds: Int
)