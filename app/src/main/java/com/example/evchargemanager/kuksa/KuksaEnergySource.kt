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
        currentEnergyKwh = read(VssPaths.CURRENT_ENERGY).asDouble(),
        netCapacityKwh = read(VssPaths.NET_CAPACITY).asDouble(),
        consumptionKwhPer100Km = read(VssPaths.CONSUMPTION).asDouble(),
        powerW = read(VssPaths.CURRENT_POWER).asDouble(),
        isCharging = read(VssPaths.IS_CHARGING).asBoolean(),
        cableConnected = read(VssPaths.CABLE_CONNECTED).asBoolean(),
        chargeLimitPercent = read(VssPaths.CHARGE_LIMIT).asDouble(),
        state = read(VssPaths.STATE).asText()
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

    /** One call: Enabled, StartTime, Days, CableConnected, IsCharging, State (in this order). */
    suspend fun readScheduleRunnerSignals(): List<KuksaValue>? = withContext(Dispatchers.IO) {
        if (connection.state.value !is KuksaConnectionState.Connected) return@withContext null
        try {
            connection.client.getValues(
                listOf(
                    VssPaths.SCHEDULE_ENABLED,
                    VssPaths.SCHEDULE_START_TIME,
                    VssPaths.SCHEDULE_DAYS,
                    VssPaths.CABLE_CONNECTED,
                    VssPaths.IS_CHARGING,
                    VssPaths.STATE
                )
            )
        } catch (e: Exception) {
            Log.w(TAG, "Could not read the schedule runner signals: ${e.message}")
            null
        }
    }

    /** One call: State, CurrentPower, CurrentEnergy, NetCapacity, ChargeLimit (in this order). */
    suspend fun readSimulatorSignals(): List<KuksaValue>? = withContext(Dispatchers.IO) {
        if (connection.state.value !is KuksaConnectionState.Connected) return@withContext null
        try {
            connection.client.getValues(
                listOf(
                    VssPaths.STATE,
                    VssPaths.CURRENT_POWER,
                    VssPaths.CURRENT_ENERGY,
                    VssPaths.NET_CAPACITY,
                    VssPaths.CHARGE_LIMIT,
                    VssPaths.CABLE_CONNECTED
                )
            )
        } catch (e: Exception) {
            Log.w(TAG, "Could not read the simulator signals: ${e.message}")
            null
        }
    }

    /** Reads the three schedule signals in one call: Enabled, StartTime, Days (in this order). */
    private suspend fun readScheduleSignals(): List<KuksaValue>? = withContext(Dispatchers.IO) {
        if (connection.state.value !is KuksaConnectionState.Connected) return@withContext null
        try {
            connection.client.getValues(
                listOf(VssPaths.SCHEDULE_ENABLED, VssPaths.SCHEDULE_START_TIME, VssPaths.SCHEDULE_DAYS)
            )
        } catch (e: Exception) {
            Log.w(TAG, "Could not read the schedule: ${e.message}")
            null
        }
    }

    /** Emits the schedule signals whenever they change. Nothing is emitted while the databroker can't be read. */
    fun scheduleSignals(intervalMs: Long = 1_000): Flow<List<KuksaValue>> = flow {
        while (true) {
            readScheduleSignals()?.let { emit(it) }
            delay(intervalMs)
        }
    }.distinctUntilChanged()
}

private fun KuksaValue?.asDouble(): Double? = (this as? KuksaValue.NumberValue)?.value
private fun KuksaValue?.asBoolean(): Boolean? = (this as? KuksaValue.BooleanValue)?.value
private fun KuksaValue?.asText(): String? = (this as? KuksaValue.Text)?.value