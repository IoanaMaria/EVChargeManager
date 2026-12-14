package com.example.evchargemanager.kuksa

import android.util.Log
import com.example.evchargemanager.kuksa.dto.KuksaChargingReading
import com.example.evchargemanager.kuksa.dto.KuksaValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import com.example.evchargemanager.kuksa.dto.KuksaWriteValue
import kotlinx.coroutines.withContext

private const val TAG = "KuksaEnergySource"

class KuksaEnergySource(
    private val connection: KuksaConnection,
    private val pollIntervalMs: Long = 1_000
) {

    /** Emits a reading whenever it differs from the previous one. */
    fun readings(): Flow<KuksaChargingReading> = flow {
        while (true) {
            emit(readOnce())
            delay(pollIntervalMs)
        }
    }
        .distinctUntilChanged()
        .flowOn(Dispatchers.IO)   // getValue is a blocking network call

    private fun readOnce(): KuksaChargingReading = KuksaChargingReading(
        stateOfChargePercent = read(VssPaths.STATE_OF_CHARGE).asDouble(),
        powerW = read(VssPaths.CURRENT_POWER).asDouble(),
        rangeMeters = read(VssPaths.RANGE).asDouble(),
        isCharging = read(VssPaths.IS_CHARGING).asBoolean(),
        cableConnected = read(VssPaths.CABLE_CONNECTED).asBoolean(),
        chargeLimitPercent = read(VssPaths.CHARGE_LIMIT).asDouble(),
        timeToCompleteSeconds = read(VssPaths.TIME_TO_COMPLETE).asDouble(),
        state = read(VssPaths.STATE).asText(),
        sessionStartedAt = read(VssPaths.SESSION_STARTED_AT).asText(),
        sessionDurationSeconds = read(VssPaths.SESSION_DURATION).asDouble(),
        sessionEnergyKwh = read(VssPaths.SESSION_ENERGY_ADDED).asDouble(),
        sessionAveragePowerKw = read(VssPaths.SESSION_AVERAGE_POWER).asDouble()
    )

    /** One signal, or null when it can't be read (not connected, no value, error). */
    private fun read(path: String): KuksaValue? {
        if (connection.state.value !is KuksaConnectionState.Connected) return null
        return try {
            connection.client.getValue(path)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Could not read $path: ${e.message}")
            null
        }
    }

    suspend fun publish(path: String, value: KuksaWriteValue): Boolean = withContext(Dispatchers.IO) {
        try {
            connection.client.publishValue(path, value)
            true
        } catch (e: Exception) {
            Log.w(TAG, "Could not write $path: ${e.message}")
            false
        }
    }
}

private fun KuksaValue?.asDouble(): Double? = (this as? KuksaValue.NumberValue)?.value
private fun KuksaValue?.asBoolean(): Boolean? = (this as? KuksaValue.BooleanValue)?.value
private fun KuksaValue?.asText(): String? = (this as? KuksaValue.Text)?.value