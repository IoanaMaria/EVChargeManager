package com.example.evchargemanager.domain.model

import java.time.LocalTime
import kotlin.time.Duration

enum class ChargingState { Idle, Charging, Completed, Interrupted }

/**
 * Live charging state of the vehicle. Plain data, no formatting:
 * the UI decides how to turn these values into text.
 */
data class ChargingStatus(
    val state: ChargingState,
    val batteryPercent: Float,
    val powerKw: Double,
    val energyAddedKwh: Double,
    val timeRemaining: Duration?,      // null when not charging
    val estimatedRangeKm: Int,
    val sessionStart: LocalTime?,      // null when there is no session
    val sessionDuration: Duration,
    val averagePowerKw: Double,
    val batteryLifeRemaining: Duration? = null // null when the range is unknown
) {
    companion object {
        /** Shown until the first real value arrives. */
        val Empty = ChargingStatus(
            state = ChargingState.Idle,
            batteryPercent = 0f,
            powerKw = 0.0,
            energyAddedKwh = 0.0,
            timeRemaining = null,
            estimatedRangeKm = 0,
            sessionStart = null,
            sessionDuration = Duration.ZERO,
            averagePowerKw = 0.0,
            batteryLifeRemaining = null
        )
    }
}
