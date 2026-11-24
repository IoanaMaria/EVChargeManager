package com.example.evchargemanager.ui.charging

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.evchargemanager.app.EvChargeApplication
import com.example.evchargemanager.domain.repository.VehicleEnergyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChargingViewModel(
    private val repository: VehicleEnergyRepository
) : ViewModel() {

    private val activeDialog = MutableStateFlow<ChargingDialog?>(null)

    val uiState: StateFlow<ChargingUiState> =
        combine(repository.chargeLimit, activeDialog) { limit, dialog ->
            ChargingUiState(chargeLimit = limit, activeDialog = dialog)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Companion.WhileSubscribed(5_000),
            initialValue = ChargingUiState()
        )

    fun showDialog(dialog: ChargingDialog) = activeDialog.update { dialog }
    fun dismissDialog() = activeDialog.update { null }

    fun onChargeLimitConfirmed(limit: Int) {
        require(limit in 50..100)          // domain rule lives here until you add a use case
        viewModelScope.launch {
            repository.setChargeLimit(limit)
            dismissDialog()
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app =
                    this[ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY] as EvChargeApplication
                ChargingViewModel(app.container.vehicleEnergyRepository)
            }
        }
    }
}