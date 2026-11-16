package com.example.evchargemanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.*
import com.example.evchargemanager.repository.EVChargingRepository

class EVChargingViewModel(
    private val repository: EVChargingRepository
) : ViewModel() {

    var chargingLimit by mutableIntStateOf(
        repository.getChargingLimit()
    )
        private set

    fun updateChargingLimit(newLimit: Int) {
        repository.updateChargingLimit(newLimit)

        chargingLimit = repository.getChargingLimit()
    }
}