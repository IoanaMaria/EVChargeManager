package com.example.evchargemanager.ui.charging

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.evchargemanager.app.EvChargeApplication
import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.repository.VehicleEnergyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.evchargemanager.domain.model.ChargingState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class ChargingViewModel(
    private val repository: VehicleEnergyRepository
) : ViewModel() {

    private val activeDialog = MutableStateFlow<ChargingDialog?>(null)

    val uiState: StateFlow<ChargingUiState> =
        combine(
            repository.chargingStatus,
            repository.chargeLimit,
            repository.chargeSchedule,
            activeDialog
        ) { status, limit, schedule, dialog ->
            ChargingUiState(
                status = status,
                chargeLimit = limit,
                schedule = schedule,
                activeDialog = dialog
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ChargingUiState()
        )

    init {
        // Shows Completed / Interrupted only when charging actually ends,
        // not when the app starts and the car is already full or idle.
        viewModelScope.launch {
            var previous: ChargingState? = null
            repository.chargingStatus
                .map { it.state }
                .distinctUntilChanged()
                .collect { current ->
                    if (previous == ChargingState.Charging) {
                        when (current) {
                            ChargingState.Completed -> showDialog(ChargingDialog.Completed)
                            ChargingState.Interrupted -> showDialog(ChargingDialog.Interrupted)
                            else -> Unit
                        }
                    }
                    // The interruption is over, for example because the cable is back: close its dialog.
                    if (current != ChargingState.Interrupted) {
                        activeDialog.update { if (it == ChargingDialog.Interrupted) null else it }
                    }
                    previous = current
                }
        }
    }

    fun onRetryCharging() {
        viewModelScope.launch {
            repository.startCharging()
            dismissDialog()
        }
    }

    fun showDialog(dialog: ChargingDialog) = activeDialog.update { dialog }
    fun dismissDialog() = activeDialog.update { null }

    fun onChargeLimitConfirmed(limit: Int) {
        require(limit in 50..100)          // domain rule lives here until you add a use case
        viewModelScope.launch {
            repository.setChargeLimit(limit)
            dismissDialog()
        }
    }

    fun onScheduleConfirmed(schedule: ChargeSchedule) {
        viewModelScope.launch {
            repository.setChargeSchedule(schedule)
            dismissDialog()
        }
    }

    fun onStartCharging() {
        viewModelScope.launch { repository.startCharging() }
    }

    fun onStopChargingConfirmed() {
        viewModelScope.launch {
            repository.stopCharging()
            dismissDialog()
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as EvChargeApplication
                ChargingViewModel(app.container.vehicleEnergyRepository)
            }
        }
    }
}
