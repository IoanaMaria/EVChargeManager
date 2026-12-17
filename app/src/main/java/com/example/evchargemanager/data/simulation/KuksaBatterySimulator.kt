package com.example.evchargemanager.data.simulation

import android.util.Log
import com.example.evchargemanager.data.mapper.DEFAULT_CHARGE_LIMIT_PERCENT
import com.example.evchargemanager.kuksa.KuksaEnergySource
import com.example.evchargemanager.kuksa.VssPaths
import com.example.evchargemanager.kuksa.dto.KuksaValue
import com.example.evchargemanager.kuksa.dto.KuksaWriteValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant

private const val TAG = "KuksaBatterySimulator"
private const val TICK_MS = 1_000L
private const val WATTS_PER_KILOWATT = 1_000.0
private const val MILLIS_PER_HOUR = 3_600_000.0

// A little margin, so the rounding of the stored energy can't reset the state right after completing.
private const val COMPLETED_TOLERANCE_KWH = 0.05

/**
 * DEMO ONLY. A real vehicle updates the battery energy while it charges.
 * Here the app does it: every second while the state is CHARGING, it adds
 * power x time to CurrentEnergy. At the charge limit, it sets the state to COMPLETED.
 * Delete this class (and its line in AppContainer) when a real provider takes over.
 * The simulator interrupts charging when the cable is pulled and continues it when
 * the cable is back.
 */
class KuksaBatterySimulator(
    private val source: KuksaEnergySource,
    private val scope: CoroutineScope,
    private val now: () -> Instant = { Instant.now() }
) {
    private var job: Job? = null
    private var lastTick: Instant? = null

    fun start() {
        if (job?.isActive == true) return
        job = scope.launch {
            while (isActive) {
                try {
                    tick()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Simulation step failed: ${e.message}")
                }
                delay(TICK_MS)
            }
        }
    }

    private suspend fun tick() {
        val current = now()
        val previous = lastTick
        lastTick = current

        val signals = source.readSimulatorSignals() ?: return
        val state = (signals[0] as? KuksaValue.Text)?.value
        val cableConnected = (signals[5] as? KuksaValue.BooleanValue)?.value

        // The cable is back after an interruption: the vehicle is ready again.
        if (state.equals("INTERRUPTED", ignoreCase = true) && cableConnected == true) {
            recover()
            return
        }

        // "Completed" is true only while the battery is at the limit. If the energy is lowered
        // (a new trip, or a test value), the vehicle is idle again.
        if (state.equals("COMPLETED", ignoreCase = true)) {
            val energy = (signals[2] as? KuksaValue.NumberValue)?.value
            val capacity = (signals[3] as? KuksaValue.NumberValue)?.value
            val limit = (signals[4] as? KuksaValue.NumberValue)?.value ?: DEFAULT_CHARGE_LIMIT_PERCENT.toDouble()
            if (energy != null && capacity != null && energy < capacity * limit / 100.0 - COMPLETED_TOLERANCE_KWH) {
                markIdle()
            }
            return
        }

        if (!state.equals("CHARGING", ignoreCase = true)) return

        // Only an explicit "false" counts. An empty signal means unknown, and doesn't interrupt.
        if (cableConnected == false) {
            interrupt()
            return
        }
        if (previous == null) return

        val powerKw = ((signals[1] as? KuksaValue.NumberValue)?.value ?: 0.0) / WATTS_PER_KILOWATT
        val energyKwh = (signals[2] as? KuksaValue.NumberValue)?.value ?: return
        val capacityKwh = (signals[3] as? KuksaValue.NumberValue)?.value ?: return
        val limitPercent = (signals[4] as? KuksaValue.NumberValue)?.value
            ?: DEFAULT_CHARGE_LIMIT_PERCENT.toDouble()
        val targetKwh = capacityKwh * limitPercent / 100.0

        if (energyKwh >= targetKwh) {
            complete()
            return
        }
        if (powerKw <= 0.0) return

        val hours = Duration.between(previous, current).toMillis() / MILLIS_PER_HOUR
        val newEnergyKwh = energyKwh + powerKw * hours
        if (newEnergyKwh >= targetKwh) {
            source.publish(VssPaths.CURRENT_ENERGY, KuksaWriteValue.FloatValue(targetKwh.toFloat()))
            complete()
        } else {
            source.publish(VssPaths.CURRENT_ENERGY, KuksaWriteValue.FloatValue(newEnergyKwh.toFloat()))
        }
    }

    /** The limit is reached: charging ends, and the screen opens the Charging Completed dialog. */
    private suspend fun complete() {
        Log.d(TAG, "Charge limit reached")
        source.publish(VssPaths.IS_CHARGING, KuksaWriteValue.BooleanValue(false))
        source.publish(VssPaths.STATE, KuksaWriteValue.Text("COMPLETED"))
    }

    /** The battery is below the limit again: the "charging completed" state ends. */
    private suspend fun markIdle() {
        Log.d(TAG, "The battery is below the charge limit again")
        source.publish(VssPaths.STATE, KuksaWriteValue.Text("IDLE"))
    }

    /** The cable was pulled while charging: charging stops, and the screen opens the Interrupted dialog. */
    private suspend fun interrupt() {
        Log.d(TAG, "The cable was disconnected while charging")
        source.publish(VssPaths.IS_CHARGING, KuksaWriteValue.BooleanValue(false))
        source.publish(VssPaths.STATE, KuksaWriteValue.Text("INTERRUPTED"))
    }

    /** The cable is connected again after an interruption: charging continues. */
    private suspend fun recover() {
        Log.d(TAG, "The cable is connected again, charging continues")
        source.publish(VssPaths.IS_CHARGING, KuksaWriteValue.BooleanValue(true))
        source.publish(VssPaths.STATE, KuksaWriteValue.Text("CHARGING"))
    }
}