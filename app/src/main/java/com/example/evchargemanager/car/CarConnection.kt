package com.example.evchargemanager.car

import android.car.Car
import android.car.hardware.property.CarPropertyManager
import android.content.Context
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

/**
 * Owns the connection to the car service and hands out the [CarPropertyManager].
 * Only works on a device with FEATURE_AUTOMOTIVE; check that before creating it.
 */
class CarConnection(context: Context) {

    private val appContext = context.applicationContext
    private val manager = MutableStateFlow<CarPropertyManager?>(null)
    private val permissionVersion = MutableStateFlow(0)
    private var car: Car? = null

    /**
     * The current property manager, or null while the car service is not ready.
     * Emits again when the service restarts, and when [onPermissionsChanged] is
     * called, so everything that listens re-subscribes.
     */
    val propertyManager: Flow<CarPropertyManager?> =
        combine(manager, permissionVersion) { current, _ -> current }

    /** For one-off writes. Null while the car service is not ready. */
    val currentManager: CarPropertyManager?
        get() = manager.value

    fun connect() {
        if (car != null) return

        car = Car.createCar(
            appContext,
            Handler(Looper.getMainLooper()),
            Car.CAR_WAIT_TIMEOUT_DO_NOT_WAIT,
            Car.CarServiceLifecycleListener { connectedCar, ready ->
                manager.value = if (ready) {
                    connectedCar.getCarManager(Car.PROPERTY_SERVICE) as? CarPropertyManager
                } else {
                    null
                }
            }
        )
    }

    fun disconnect() {
        car?.disconnect()
        car = null
        manager.value = null
    }

    /** Call after the user answered a permission dialog, so failed subscriptions are retried. */
    fun onPermissionsChanged() {
        permissionVersion.update { it + 1 }
    }

    companion object {
        /** Runtime permissions the app has to ask for. Car.PERMISSION_ENERGY is listed as "dangerous". */
        val RUNTIME_PERMISSIONS: Array<String> = arrayOf(Car.PERMISSION_ENERGY)
    }
}
