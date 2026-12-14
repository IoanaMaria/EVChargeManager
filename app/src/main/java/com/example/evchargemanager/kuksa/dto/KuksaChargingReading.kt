package com.example.evchargemanager.kuksa.dto

/** Raw values as KUKSA delivers them. null = no value yet, or the signal can't be read. */
data class KuksaChargingReading(
    val stateOfChargePercent: Double?,
    val powerW: Double?,
    val rangeMeters: Double?,
    val isCharging: Boolean?,
    val cableConnected: Boolean?,
    val chargeLimitPercent: Double?,
    val timeToCompleteSeconds: Double?,
    val state: String?,                    // IDLE / CHARGING / COMPLETED / INTERRUPTED
    val sessionStartedAt: String?,         // ISO 8601, UTC
    val sessionDurationSeconds: Double?,
    val sessionEnergyKwh: Double?,
    val sessionAveragePowerKw: Double?
) {
    val hasData: Boolean
        get() = listOf(
            stateOfChargePercent, powerW, rangeMeters, chargeLimitPercent, timeToCompleteSeconds,
            sessionDurationSeconds, sessionEnergyKwh, sessionAveragePowerKw
        ).any { it != null } ||
                isCharging != null || cableConnected != null || state != null || sessionStartedAt != null
}