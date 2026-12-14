package com.example.evchargemanager.data.repository

import android.util.Log
import com.example.evchargemanager.data.mapper.toChargeLimit
import com.example.evchargemanager.data.mapper.toChargingStatus
import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.model.ChargingStatus
import com.example.evchargemanager.domain.repository.VehicleEnergyRepository
import com.example.evchargemanager.kuksa.KuksaEnergySource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn

private const val TAG = "KuksaVehicleEnergyRepo"
private const val DEFAULT_CHARGE_LIMIT = 80

/** VehicleEnergyRepository backed by the KUKSA databroker. [scope] must live as long as the app. */
class KuksaVehicleEnergyRepository(
    source: KuksaEnergySource,
    scope: CoroutineScope
) : VehicleEnergyRepository {

    // One polling loop for everybody, started when the first collector arrives.
    private val readings = source.readings()
        .shareIn(scope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    // Until step 7, the schedule is only kept in memory.
    private val schedule = MutableStateFlow(ChargeSchedule.Default)

    // Readings without any value (not connected yet, or nothing set) are skipped,
    // so the screen keeps showing its initial state.
    override val chargingStatus: Flow<ChargingStatus> = readings
        .filter { it.hasData }
        .map { it.toChargingStatus() }
        .distinctUntilChanged()

    override val chargeLimit: Flow<Int> = readings
        .map { it.chargeLimitPercent.toChargeLimit(default = DEFAULT_CHARGE_LIMIT) }
        .distinctUntilChanged()

    override val chargeSchedule: Flow<ChargeSchedule> = schedule.asStateFlow()

    override suspend fun setChargeLimit(limit: Int) {
        Log.w(TAG, "Writing the charge limit to KUKSA is not implemented yet (step 7)")
    }

    override suspend fun setChargeSchedule(schedule: ChargeSchedule) {
        this.schedule.value = schedule
    }

    override suspend fun startCharging() {
        Log.w(TAG, "Start charging through KUKSA is not implemented yet (step 7)")
    }

    override suspend fun stopCharging() {
        Log.w(TAG, "Stop charging through KUKSA is not implemented yet (step 7)")
    }
}