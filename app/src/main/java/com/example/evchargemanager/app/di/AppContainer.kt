package com.example.evchargemanager.app.di

import android.content.Context
import android.content.pm.PackageManager
import com.example.evchargemanager.car.CarConnection
import com.example.evchargemanager.car.CarEnergySource
import com.example.evchargemanager.data.fake.FakeVehicleEnergyRepository
import com.example.evchargemanager.data.repository.CarVehicleEnergyRepository
import com.example.evchargemanager.domain.repository.VehicleEnergyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AppContainer(context: Context) {

    private val appContext = context.applicationContext ?: context

    /** Lives as long as the app; the repository's shared flows run in it. */
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** The connection to the car, or null when this is not an Android Automotive device. */
    val carConnection: CarConnection? by lazy {
        if (appContext.packageManager.hasSystemFeature(PackageManager.FEATURE_AUTOMOTIVE)) {
            CarConnection(appContext).also { it.connect() }
        } else {
            null
        }
    }

    private val useFakeData = true   // set to false for the real car

    val vehicleEnergyRepository: VehicleEnergyRepository by lazy {
        if (useFakeData) {
            FakeVehicleEnergyRepository()
        } else {
            carConnection
                ?.let { CarVehicleEnergyRepository(CarEnergySource(it), appScope) }
                ?: FakeVehicleEnergyRepository()
        }
    }
}
