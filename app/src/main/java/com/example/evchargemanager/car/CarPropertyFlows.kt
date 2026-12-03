package com.example.evchargemanager.car

import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import android.util.Log
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

/** All EV properties are vehicle-wide, which is area id 0. */
internal const val GLOBAL_AREA_ID = 0

private const val TAG = "CarPropertyFlows"

/**
 * Values of one car property: first a one-time read of the current value, then every
 * change the car reports. Emits nothing when the property cannot be read (not
 * supported, permission missing); the reason is written to the log.
 */
internal fun CarPropertyManager.observeValues(propertyId: Int, rate: Float): Flow<Any> =
    callbackFlow {
        val callback = object : CarPropertyManager.CarPropertyEventCallback {
            override fun onChangeEvent(value: CarPropertyValue<*>) {
                value.value?.let { trySend(it) }
            }

            override fun onErrorEvent(propId: Int, zone: Int) {
                Log.w(TAG, "Error event for property $propId (area $zone)")
            }
        }

        // ON_CHANGE properties may not report until they change, so read the current value first.
        readOnce(propertyId)?.let { trySend(it) }

        val registered = try {
            // registerCallback is deprecated in favour of subscribePropertyEvents, but it
            // works on every Android Automotive version. Migrate when minSdk allows.
            @Suppress("DEPRECATION")
            registerCallback(callback, propertyId, rate)
        } catch (e: Exception) {
            Log.w(TAG, "Could not subscribe to property $propertyId", e)
            false
        }

        if (!registered) {
            Log.w(TAG, "Property $propertyId is not available, no live updates")
            close()
            return@callbackFlow
        }

        awaitClose {
            try {
                unregisterCallback(callback)
            } catch (e: Exception) {
                Log.w(TAG, "Could not unsubscribe from property $propertyId", e)
            }
        }
    }

private fun CarPropertyManager.readOnce(propertyId: Int): Any? =
    try {
        getProperty<Any>(propertyId, GLOBAL_AREA_ID)?.value
    } catch (e: Exception) {
        Log.w(TAG, "Could not read property $propertyId", e)
        null
    }

internal fun CarPropertyManager.observeFloat(propertyId: Int): Flow<Float> =
    observeValues(propertyId, CarPropertyManager.SENSOR_RATE_NORMAL).filterIsInstance<Float>()

internal fun CarPropertyManager.observeInt(propertyId: Int): Flow<Int> =
    observeValues(propertyId, CarPropertyManager.SENSOR_RATE_NORMAL).filterIsInstance<Int>()

/**
 * Re-subscribes whenever the property manager changes (car service restart, permission
 * answered). Emits null first, so a combine of several properties does not wait for the
 * slowest one, and null again while the car service is not ready.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun <T : Any> Flow<CarPropertyManager?>.observeWith(
    property: CarPropertyManager.() -> Flow<T>
): Flow<T?> = flatMapLatest { manager ->
    if (manager == null) {
        flowOf<T?>(null)
    } else {
        flow<T?> {
            emit(null)
            emitAll(manager.property())
        }
    }
}
