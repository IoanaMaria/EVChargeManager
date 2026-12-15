package com.example.evchargemanager.kuksa.dto

/** Raw values as KUKSA delivers them. null = no value yet, or the signal can't be read. */
data class KuksaChargingReading(
    val currentEnergyKwh: Double? = null,
    val netCapacityKwh: Double? = null,
    val consumptionKwhPer100Km: Double? = null,
    val powerW: Double?,
    val isCharging: Boolean?,
    val cableConnected: Boolean?,
    val chargeLimitPercent: Double?,
    val state: String?                    // IDLE / CHARGING / COMPLETED / INTERRUPTED
) {
    val hasData: Boolean
        get() = listOf(
            currentEnergyKwh, netCapacityKwh, consumptionKwhPer100Km, powerW, chargeLimitPercent
        ).any { it != null } ||
                isCharging != null || cableConnected != null || state != null
}