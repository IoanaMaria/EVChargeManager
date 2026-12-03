package com.example.evchargemanager.data.cache

import com.example.evchargemanager.domain.model.ChargingState
import java.time.Duration as JavaDuration
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/** What the "Charging Session" card shows. */
data class ChargeSessionInfo(
    val startedAt: LocalTime? = null,
    val energyAddedKwh: Double = 0.0,
    val duration: Duration = Duration.ZERO,
    val averagePowerKw: Double = 0.0
)

/**
 * The car does not report session values, so they are worked out here.
 * A session starts when the state becomes Charging. When charging ends, the last
 * values are kept (so the card still shows the finished session) until a new one starts.
 *
 * Not thread-safe: call it from one coroutine only.
 */
class ChargeSessionTracker(private val now: () -> Instant = { Instant.now() }) {

    private var startInstant: Instant? = null
    private var startLevelWh: Float? = null
    private var wasCharging = false
    private var info = ChargeSessionInfo()

    /** The session values as they are now, without treating the call as a new reading. */
    fun current(): ChargeSessionInfo = info

    fun update(state: ChargingState, batteryLevelWh: Float?): ChargeSessionInfo {
        if (state != ChargingState.Charging) {
            wasCharging = false
            return info
        }

        val current = now()

        if (!wasCharging) {
            wasCharging = true
            startInstant = current
            startLevelWh = batteryLevelWh
            info = ChargeSessionInfo(startedAt = current.atZone(ZoneId.systemDefault()).toLocalTime())
        }
        if (startLevelWh == null) startLevelWh = batteryLevelWh   // level arrived after the session began

        val start = startInstant ?: current
        val startLevel = startLevelWh
        val duration = JavaDuration.between(start, current).toMillis().milliseconds

        val energyKwh = if (batteryLevelWh != null && startLevel != null) {
            ((batteryLevelWh - startLevel) / WH_PER_KWH).coerceAtLeast(0.0)
        } else {
            info.energyAddedKwh
        }

        val hours = duration.inWholeMilliseconds / MILLIS_PER_HOUR
        val averageKw = if (hours > 0) energyKwh / hours else 0.0

        info = info.copy(
            energyAddedKwh = energyKwh,
            duration = duration,
            averagePowerKw = averageKw
        )
        return info
    }

    private companion object {
        const val WH_PER_KWH = 1_000.0
        const val MILLIS_PER_HOUR = 3_600_000.0
    }
}
