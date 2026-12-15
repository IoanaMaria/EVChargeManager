package com.example.evchargemanager.data.cache

import com.example.evchargemanager.domain.model.ChargingState
import java.time.Instant
import java.time.ZoneId
import java.time.Duration as JavaDuration
import kotlin.time.Duration.Companion.milliseconds

/**
 * Works out the session values for the KUKSA source. A session starts when the state becomes
 * Charging. The energy is the power added up over time (kW x hours). With no power, the energy
 * stays at 0 while the start time and the duration still run. When charging ends, the last values
 * are kept until a new session starts.
 *
 * Not thread-safe: call it from one coroutine only.
 */
class KuksaPowerSessionTracker(private val now: () -> Instant = { Instant.now() }) {

    private var startInstant: Instant? = null
    private var lastUpdate: Instant? = null
    private var energyKwh = 0.0
    private var wasCharging = false
    private var info = ChargeSessionInfo()

    fun update(state: ChargingState, powerKw: Double): ChargeSessionInfo {
        if (state != ChargingState.Charging) {
            wasCharging = false
            lastUpdate = null
            return info
        }

        val current = now()
        if (!wasCharging) {
            wasCharging = true
            startInstant = current
            lastUpdate = current
            energyKwh = 0.0
            info = ChargeSessionInfo(startedAt = current.atZone(ZoneId.systemDefault()).toLocalTime(),
                startedAtInstant = current
            )
        }

        val previous = lastUpdate ?: current
        energyKwh += powerKw * JavaDuration.between(previous, current).toMillis() / MILLIS_PER_HOUR
        lastUpdate = current

        val duration = JavaDuration.between(startInstant ?: current, current).toMillis().milliseconds
        val hours = duration.inWholeMilliseconds / MILLIS_PER_HOUR
        info = info.copy(
            energyAddedKwh = energyKwh,
            duration = duration,
            averagePowerKw = if (hours > 0) energyKwh / hours else 0.0
        )
        return info
    }

    private companion object {
        const val MILLIS_PER_HOUR = 3_600_000.0
    }
}