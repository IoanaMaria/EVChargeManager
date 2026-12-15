package com.example.evchargemanager.data.repository

import android.util.Log
import com.example.evchargemanager.data.mapper.toChargeLimit
import com.example.evchargemanager.data.mapper.toChargingStatus
import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.model.ChargingStatus
import com.example.evchargemanager.domain.repository.VehicleEnergyRepository
import com.example.evchargemanager.kuksa.KuksaEnergySource
import com.example.evchargemanager.kuksa.VssPaths
import com.example.evchargemanager.kuksa.dto.KuksaWriteValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import com.example.evchargemanager.data.mapper.toChargeSchedule
import java.time.format.DateTimeFormatter
import com.example.evchargemanager.data.cache.KuksaPowerSessionTracker
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import com.example.evchargemanager.domain.model.ChargingState
import com.example.evchargemanager.data.cache.ChargeSessionInfo
import java.time.temporal.ChronoUnit
import com.example.evchargemanager.data.mapper.DEFAULT_CHARGE_LIMIT_PERCENT
import com.example.evchargemanager.data.mapper.KuksaBatteryOutputs

private const val TAG = "KuksaVehicleEnergyRepo"
private val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

private const val SESSION_PUBLISH_INTERVAL_MS = 5_000L

private data class Snapshot(
    val status: ChargingStatus,
    val session: ChargeSessionInfo,
    val battery: KuksaBatteryOutputs
)

/** VehicleEnergyRepository backed by the KUKSA databroker. [scope] must live as long as the app. */
class KuksaVehicleEnergyRepository(
    private val source: KuksaEnergySource,
    scope: CoroutineScope
) : VehicleEnergyRepository {

    // One polling loop for everybody, started when the first collector arrives.
    private val readings = source.readings()
        .shareIn(scope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    // The schedule lives in the databroker. One polling loop, shared like the readings.
    private val scheduleSignals = source.scheduleSignals()
        .shareIn(scope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    private val sessionTracker = KuksaPowerSessionTracker()

    // The screen's status and the session values travel together, so the tracker runs once.
    private val snapshots: Flow<Snapshot> = combine(
        readings.filter { it.hasData },
        ticker(1_000)
    ) { reading, _ -> reading }
        .map { reading ->
            val base = reading.toChargingStatus()
            val session = sessionTracker.update(base.state, base.powerKw)
            Snapshot(
                status = base.copy(
                    energyAddedKwh = session.energyAddedKwh,
                    sessionStart = session.startedAt,
                    sessionDuration = session.duration,
                    averagePowerKw = session.averagePowerKw
                ),
                session = session,
                battery = KuksaBatteryOutputs(
                    percent = if (reading.currentEnergyKwh != null && reading.netCapacityKwh != null) {
                        base.batteryPercent
                    } else {
                        null
                    },
                    rangeMeters = if (reading.currentEnergyKwh != null && reading.consumptionKwhPer100Km != null) {
                        base.estimatedRangeKm * 1_000
                    } else {
                        null
                    },
                    // 0 when nothing is charging, as the VSS description says
                    timeToCompleteSeconds = (base.timeRemaining?.inWholeSeconds ?: 0L).toInt()
                )
            )
        }
        .distinctUntilChanged()
        .shareIn(scope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    override val chargingStatus: Flow<ChargingStatus> = snapshots
        .map { it.status }
        .distinctUntilChanged()

    init {
        // Publishes to the databroker what the app works out: the session values and the battery values.
        // The screen doesn't wait for this.
        scope.launch {
            var wasCharging = false
            var lastSessionMs = 0L
            var lastBatteryMs = 0L
            var lastBattery: KuksaBatteryOutputs? = null
            snapshots.collect { snapshot ->
                val charging = snapshot.status.state == ChargingState.Charging
                val nowMs = System.currentTimeMillis()

                // Session: when charging starts, every 5 seconds while charging, once when it ends.
                val sessionDue = if (charging) {
                    !wasCharging || nowMs - lastSessionMs >= SESSION_PUBLISH_INTERVAL_MS
                } else {
                    wasCharging
                }
                if (sessionDue) {
                    lastSessionMs = nowMs
                    publishSession(snapshot.session)
                }

                // Battery: every change while nothing is charging, at most every 5 seconds while charging.
                val batteryDue = snapshot.battery != lastBattery &&
                        (!charging || !wasCharging || nowMs - lastBatteryMs >= SESSION_PUBLISH_INTERVAL_MS)
                if (batteryDue) {
                    lastBatteryMs = nowMs
                    if (publishBattery(snapshot.battery)) lastBattery = snapshot.battery
                }

                wasCharging = charging
            }
        }
    }

    override val chargeLimit: Flow<Int> = readings
        .map { it.chargeLimitPercent.toChargeLimit(default = DEFAULT_CHARGE_LIMIT_PERCENT) }
        .distinctUntilChanged()

    override val chargeSchedule: Flow<ChargeSchedule> = scheduleSignals
        .map { it.toChargeSchedule() }
        .distinctUntilChanged()

    override suspend fun setChargeSchedule(schedule: ChargeSchedule) {
        val ok = source.publish(VssPaths.SCHEDULE_ENABLED, KuksaWriteValue.BooleanValue(schedule.enabled)) &&
                source.publish(
                    VssPaths.SCHEDULE_START_TIME,
                    KuksaWriteValue.Text(schedule.startTime.format(TIME_FORMAT))
                ) &&
                source.publish(
                    VssPaths.SCHEDULE_DAYS,
                    KuksaWriteValue.TextList(schedule.days.sortedBy { it.value }.map { it.name })
                )
        if (!ok) Log.w(TAG, "The databroker did not accept the schedule")
    }

    override suspend fun setChargeLimit(limit: Int) {
        val ok = source.publish(VssPaths.CHARGE_LIMIT, KuksaWriteValue.Uint32(limit.coerceIn(0, 100)))
        if (!ok) Log.w(TAG, "The databroker did not accept charge limit $limit")
    }

    override suspend fun startCharging() {
        source.publish(VssPaths.START_STOP, KuksaWriteValue.Text("START"))
        simulateVehicle(charging = true)
    }

    override suspend fun stopCharging() {
        source.publish(VssPaths.START_STOP, KuksaWriteValue.Text("STOP"))
        simulateVehicle(charging = false)
    }

    /**
     * DEMO ONLY. A real vehicle (a provider) would react to START/STOP and report
     * the new state. Nothing does that here, so the app plays the vehicle's role.
     * Delete this when a provider exists, and use actuate() instead of publish().
     */
    private suspend fun simulateVehicle(charging: Boolean) {
        source.publish(VssPaths.IS_CHARGING, KuksaWriteValue.BooleanValue(charging))
        source.publish(VssPaths.STATE, KuksaWriteValue.Text(if (charging) "CHARGING" else "IDLE"))
    }

    private suspend fun publishSession(session: ChargeSessionInfo) {
        val startedAt = session.startedAtInstant ?: return
        source.publish(
            VssPaths.SESSION_STARTED_AT,
            KuksaWriteValue.Text(startedAt.truncatedTo(ChronoUnit.SECONDS).toString())
        )
        source.publish(VssPaths.SESSION_DURATION, KuksaWriteValue.Uint32(session.duration.inWholeSeconds.toInt()))
        source.publish(VssPaths.SESSION_ENERGY_ADDED, KuksaWriteValue.FloatValue(session.energyAddedKwh.toFloat()))
        source.publish(VssPaths.SESSION_AVERAGE_POWER, KuksaWriteValue.FloatValue(session.averagePowerKw.toFloat()))
    }

    private suspend fun publishBattery(battery: KuksaBatteryOutputs): Boolean {
        var ok = true
        battery.percent?.let {
            ok = source.publish(VssPaths.STATE_OF_CHARGE, KuksaWriteValue.FloatValue(it)) && ok
        }
        battery.rangeMeters?.let {
            ok = source.publish(VssPaths.RANGE, KuksaWriteValue.Uint32(it)) && ok
        }
        ok = source.publish(VssPaths.TIME_TO_COMPLETE, KuksaWriteValue.Uint32(battery.timeToCompleteSeconds)) && ok
        return ok
    }
}

private fun ticker(intervalMs: Long): Flow<Unit> = flow {
    while (true) {
        emit(Unit)
        delay(intervalMs)
    }
}
