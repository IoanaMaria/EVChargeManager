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
import com.example.evchargemanager.kuksa.KuksaConnection
import kotlinx.coroutines.launch
import com.example.evchargemanager.kuksa.KuksaEnergySource
import com.example.evchargemanager.data.repository.KuksaVehicleEnergyRepository
import com.example.evchargemanager.data.schedule.ChargeScheduleRunner

enum class DataSource { Fake, Car, Kuksa }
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

    /** The one line to change when you want another data source. */
    private val dataSource = DataSource.Kuksa

    val kuksaConnection: KuksaConnection by lazy { KuksaConnection() }

    val vehicleEnergyRepository: VehicleEnergyRepository by lazy {
        when (dataSource) {
            DataSource.Fake -> FakeVehicleEnergyRepository()
            DataSource.Car -> carConnection
                ?.let { CarVehicleEnergyRepository(CarEnergySource(it), appScope) }
                ?: FakeVehicleEnergyRepository()
            /*DataSource.Kuksa -> {
                appScope.launch { kuksaConnection.connectWithRetry() }
                KuksaVehicleEnergyRepository(KuksaEnergySource(kuksaConnection), appScope)
            }*/
            DataSource.Kuksa -> {
                appScope.launch { kuksaConnection.connectWithRetry() }
                val source = KuksaEnergySource(kuksaConnection)
                val repository = KuksaVehicleEnergyRepository(source, appScope)
                ChargeScheduleRunner(source, repository, appScope).start()
                repository
            }
        }
    }
}
