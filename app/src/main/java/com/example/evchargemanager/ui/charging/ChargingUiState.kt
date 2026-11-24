package com.example.evchargemanager.ui.charging

sealed interface ChargingDialog {
    data object ChargeLimit : ChargingDialog
    data object Schedule : ChargingDialog
    data object Stop : ChargingDialog
    data object Completed : ChargingDialog
    data object Interrupted : ChargingDialog
}

data class ChargingUiState(
    val chargeLimit: Int = 80,
    val activeDialog: ChargingDialog? = null
)