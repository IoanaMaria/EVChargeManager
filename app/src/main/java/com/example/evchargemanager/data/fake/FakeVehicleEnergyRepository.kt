package com.example.evchargemanager.data.fake

import com.example.evchargemanager.domain.repository.VehicleEnergyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeVehicleEnergyRepository : VehicleEnergyRepository {

    private val _chargeLimit = MutableStateFlow(80)
    override val chargeLimit: Flow<Int> = _chargeLimit

    override suspend fun setChargeLimit(limit: Int) {
        _chargeLimit.value = limit
    }
}