package com.example.evchargemanager.car.dto

/**
 * Charging state as the car reports it. Decoded in the car/ package, so nothing
 * outside it needs the Android Car API constants.
 */
enum class CarChargeState { Unknown, Charging, FullyCharged, NotCharging, Error }

/**
 * Raw readings exactly as the car reports them, in the car's own units.
 * A value is null while the car has not delivered it yet, or cannot deliver it
 * (property not supported, permission missing).
 */
data class CarChargingReading(
    val batteryLevelWh: Float?,          // EV_BATTERY_LEVEL, watt-hours
    val batteryCapacityWh: Float?,       // INFO_EV_BATTERY_CAPACITY, watt-hours
    val chargeRateMw: Float?,            // EV_BATTERY_INSTANTANEOUS_CHARGE_RATE, milliwatts (positive = charging)
    val chargeState: CarChargeState,     // EV_CHARGE_STATE
    val timeRemainingSeconds: Int?,      // EV_CHARGE_TIME_REMAINING, seconds
    val rangeRemainingMeters: Float?     // RANGE_REMAINING, meters
) {
    /** False for the empty placeholder emitted while subscribing, before the car delivered anything. */
    val hasData: Boolean
        get() = batteryLevelWh != null || batteryCapacityWh != null || chargeRateMw != null ||
                timeRemainingSeconds != null || rangeRemainingMeters != null ||
                chargeState != CarChargeState.Unknown
}
