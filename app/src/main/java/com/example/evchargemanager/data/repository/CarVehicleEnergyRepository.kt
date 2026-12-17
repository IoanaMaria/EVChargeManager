package com.example.evchargemanager.data.repository

import android.util.Log
import com.example.evchargemanager.car.CarEnergySource
import com.example.evchargemanager.car.dto.CarChargeState
import com.example.evchargemanager.data.cache.CarChargeSessionTracker
import com.example.evchargemanager.data.mapper.toChargeLimit
import com.example.evchargemanager.data.mapper.toChargingState
import com.example.evchargemanager.data.mapper.toChargingStatus
import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.model.ChargingStatus
import com.example.evchargemanager.domain.repository.VehicleEnergyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn

private const val TAG = "CarVehicleEnergyRepo"
private const val DEFAULT_CHARGE_LIMIT = 80

/**
 * VehicleEnergyRepository backed by the Android Car API.
 * [scope] must live as long as the app, because the shared flows below are started in it.
 */
class CarVehicleEnergyRepository(
    private val source: CarEnergySource,
    scope: CoroutineScope
) : VehicleEnergyRepository {

    private val sessionTracker = CarChargeSessionTracker()

    // The car has no scheduled-charging property, so the schedule is only kept in memory for now.
    private val schedule = MutableStateFlow(ChargeSchedule.Default)

    override val chargingStatus: Flow<ChargingStatus> =
        source.chargingReadings()
            // Skip the empty placeholder emitted while subscribing; the screen keeps its loading state.
            .filter { it.hasData }
            .map { reading ->
                // An unknown charge state means "not reported yet", not "charging stopped",
                // so it must not end the running session.
                val session = if (reading.chargeState == CarChargeState.Unknown) {
                    sessionTracker.current()
                } else {
                    sessionTracker.update(reading.chargeState.toChargingState(), reading.batteryLevelWh)
                }
                reading.toChargingStatus(session)
            }
            .distinctUntilChanged()
            .shareIn(scope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    override val chargeLimit: Flow<Int> =
        source.chargeLimitPercent()
            .map { percent -> percent.toChargeLimit(default = DEFAULT_CHARGE_LIMIT) }
            .distinctUntilChanged()
            .shareIn(scope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    override val chargeSchedule: Flow<ChargeSchedule> = schedule.asStateFlow()

    // The UI changes only when the car reports the new value back, so a refused write
    // leaves the old value on screen. It is logged here; an error message for the user can follow.
    override suspend fun setChargeLimit(limit: Int) {
        if (!source.setChargeLimit(limit.toFloat())) {
            Log.w(TAG, "The car did not accept charge limit $limit%")
        }
    }

    override suspend fun setChargeSchedule(schedule: ChargeSchedule) {
        this.schedule.value = schedule
    }

    override suspend fun startCharging() {
        if (!source.setChargingEnabled(true)) Log.w(TAG, "The car did not accept start charging")
    }

    override suspend fun stopCharging() {
        if (!source.setChargingEnabled(false)) Log.w(TAG, "The car did not accept stop charging")
    }
}
