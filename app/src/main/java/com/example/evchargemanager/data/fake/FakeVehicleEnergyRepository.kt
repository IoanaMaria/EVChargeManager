package com.example.evchargemanager.data.fake

import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.model.ChargingState
import com.example.evchargemanager.domain.model.ChargingStatus
import com.example.evchargemanager.domain.repository.VehicleEnergyRepository
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.time.Duration.Companion.minutes

/** In-memory data for the emulator, previews and tests. Same values the UI used to hard-code. */
class FakeVehicleEnergyRepository : VehicleEnergyRepository {

    private val _chargingStatus = MutableStateFlow(
        ChargingStatus(
            state = ChargingState.Charging,
            batteryPercent = 62f,
            powerKw = 125.0,
            energyAddedKwh = 28.0,
            timeRemaining = 34.minutes,
            estimatedRangeKm = 310,
            sessionStart = LocalTime.of(9, 50),
            sessionDuration = 34.minutes,
            averagePowerKw = 122.0
        )
    )
    private val _chargeLimit = MutableStateFlow(80)
    private val _chargeSchedule = MutableStateFlow(ChargeSchedule.Default)

    override val chargingStatus: Flow<ChargingStatus> = _chargingStatus.asStateFlow()
    override val chargeLimit: Flow<Int> = _chargeLimit.asStateFlow()
    override val chargeSchedule: Flow<ChargeSchedule> = _chargeSchedule.asStateFlow()

    override suspend fun setChargeLimit(limit: Int) {
        _chargeLimit.value = limit
    }

    override suspend fun setChargeSchedule(schedule: ChargeSchedule) {
        _chargeSchedule.value = schedule
    }

    override suspend fun startCharging() {
        _chargingStatus.update {
            it.copy(
                state = ChargingState.Charging,
                powerKw = 125.0,
                timeRemaining = 34.minutes
            )
        }
    }

    override suspend fun stopCharging() {
        _chargingStatus.update {
            it.copy(
                state = ChargingState.Idle,
                powerKw = 0.0,
                timeRemaining = null
            )
        }
    }
}
