package com.example.evchargemanager.car

import android.car.VehiclePropertyIds
import android.car.hardware.property.CarPropertyManager
import android.car.hardware.property.EvChargeState
import android.util.Log
import com.example.evchargemanager.car.dto.CarChargeState
import com.example.evchargemanager.car.dto.CarChargingReading
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext

private const val TAG = "CarEnergySource"

/**
 * The EV properties of the car: which ones we read and write, and in which units they
 * arrive. No conversion happens here; that is the mapper's job.
 */
class CarEnergySource(private val connection: CarConnection) {

    /** All charging readings, combined into one object that updates when any value changes. */
    fun chargingReadings(): Flow<CarChargingReading> {
        val managers = connection.propertyManager

        val level = managers.observeWith { observeFloat(VehiclePropertyIds.EV_BATTERY_LEVEL) }
        val capacity = managers.observeWith { observeFloat(VehiclePropertyIds.INFO_EV_BATTERY_CAPACITY) }
        val rate = managers.observeWith { observeFloat(VehiclePropertyIds.EV_BATTERY_INSTANTANEOUS_CHARGE_RATE) }
        val state = managers.observeWith { observeInt(VehiclePropertyIds.EV_CHARGE_STATE) }
        val time = managers.observeWith { observeInt(VehiclePropertyIds.EV_CHARGE_TIME_REMAINING) }
        val range = managers.observeWith { observeFloat(VehiclePropertyIds.RANGE_REMAINING) }

        // combine() takes at most five typed flows, so it is done in two steps.
        val energy = combine(level, capacity, rate, ::Triple)
        val charge = combine(state, time, range, ::Triple)

        return combine(energy, charge) { (levelWh, capacityWh, rateMw), (stateCode, seconds, meters) ->
            CarChargingReading(
                batteryLevelWh = levelWh,
                batteryCapacityWh = capacityWh,
                chargeRateMw = rateMw,
                chargeState = stateCode.toCarChargeState(),
                timeRemainingSeconds = seconds,
                rangeRemainingMeters = meters
            )
        }.distinctUntilChanged()
    }

    /** The charge limit in percent (0 to 100); null until the car reports it. */
    fun chargeLimitPercent(): Flow<Float?> =
        connection.propertyManager.observeWith { observeFloat(VehiclePropertyIds.EV_CHARGE_PERCENT_LIMIT) }

    /** Returns false when the car refused the change or is not connected. */
    suspend fun setChargeLimit(percent: Float): Boolean = write {
        setFloatProperty(VehiclePropertyIds.EV_CHARGE_PERCENT_LIMIT, GLOBAL_AREA_ID, percent)
    }

    /** Starts or stops charging. Returns false when the car refused or is not connected. */
    suspend fun setChargingEnabled(enabled: Boolean): Boolean = write {
        setBooleanProperty(VehiclePropertyIds.EV_CHARGE_SWITCH, GLOBAL_AREA_ID, enabled)
    }

    // Writing is a blocking call into the car service, so it runs off the main thread.
    private suspend fun write(action: CarPropertyManager.() -> Unit): Boolean =
        withContext(Dispatchers.IO) {
            val manager = connection.currentManager
            if (manager == null) {
                Log.w(TAG, "Car service is not ready, nothing written")
                return@withContext false
            }
            try {
                manager.action()
                true
            } catch (e: Exception) {
                // Typically a missing control permission, which is not granted to normal apps.
                Log.w(TAG, "Writing a car property failed", e)
                false
            }
        }
}

private fun Int?.toCarChargeState(): CarChargeState = when (this) {
    EvChargeState.STATE_CHARGING -> CarChargeState.Charging
    EvChargeState.STATE_FULLY_CHARGED -> CarChargeState.FullyCharged
    EvChargeState.STATE_NOT_CHARGING -> CarChargeState.NotCharging
    EvChargeState.STATE_ERROR -> CarChargeState.Error
    else -> CarChargeState.Unknown      // STATE_UNKNOWN, null (not reported yet) or a new value
}
