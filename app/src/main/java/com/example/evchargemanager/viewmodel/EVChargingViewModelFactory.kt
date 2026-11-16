package com.example.evchargemanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.evchargemanager.repository.EVChargingRepository

class ChargingViewModelFactory(
    private val repository: EVChargingRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(
                EVChargingViewModel::class.java
            )
        ) {
            @Suppress("UNCHECKED_CAST")
            return EVChargingViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}