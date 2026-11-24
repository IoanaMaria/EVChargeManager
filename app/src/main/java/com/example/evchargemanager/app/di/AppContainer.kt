package com.example.evchargemanager.app.di

import com.example.evchargemanager.data.fake.FakeVehicleEnergyRepository
import com.example.evchargemanager.domain.repository.VehicleEnergyRepository

class AppContainer {
    // Swap this one line for the KUKSA/Car implementation later
    val vehicleEnergyRepository: VehicleEnergyRepository by lazy {
        FakeVehicleEnergyRepository()
    }
}