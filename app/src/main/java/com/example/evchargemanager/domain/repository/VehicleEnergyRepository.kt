package com.example.evchargemanager.domain.repository

import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.model.ChargingStatus
import kotlinx.coroutines.flow.Flow

interface VehicleEnergyRepository {
    val chargingStatus: Flow<ChargingStatus>
    val chargeLimit: Flow<Int>
    val chargeSchedule: Flow<ChargeSchedule>

    suspend fun setChargeLimit(limit: Int)
    suspend fun setChargeSchedule(schedule: ChargeSchedule)

    suspend fun startCharging()
    suspend fun stopCharging()
}
