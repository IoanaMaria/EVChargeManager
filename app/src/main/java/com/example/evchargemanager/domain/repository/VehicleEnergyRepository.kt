// domain/repository/VehicleEnergyRepository.kt
package com.example.evchargemanager.domain.repository

import kotlinx.coroutines.flow.Flow

interface VehicleEnergyRepository {
    val chargeLimit: Flow<Int>
    suspend fun setChargeLimit(limit: Int)
}