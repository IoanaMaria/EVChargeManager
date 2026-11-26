package com.example.evchargemanager.ui.charging

import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.model.ChargingStatus

sealed interface ChargingDialog {
    data object ChargeLimit : ChargingDialog
    data object Schedule : ChargingDialog
    data object Stop : ChargingDialog
    data object Completed : ChargingDialog
    data object Interrupted : ChargingDialog
}

data class ChargingUiState(
    val status: ChargingStatus = ChargingStatus.Empty,
    val chargeLimit: Int = 80,
    val schedule: ChargeSchedule = ChargeSchedule.Default,
    val activeDialog: ChargingDialog? = null
)
