package com.example.evchargemanager.data.schedule

import android.util.Log
import com.example.evchargemanager.data.mapper.toChargeSchedule
import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.repository.VehicleEnergyRepository
import com.example.evchargemanager.kuksa.KuksaEnergySource
import com.example.evchargemanager.kuksa.dto.KuksaValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

private const val TAG = "ChargeScheduleRunner"
private const val CHECK_INTERVAL_MS = 30_000L

/** A start is accepted up to this long after the set time. Later than that, it counts as missed. */
private val START_WINDOW: Duration = Duration.ofMinutes(5)

/**
 * DEMO ONLY. In a real vehicle, the car itself starts a scheduled charge.
 * Here the app plays that role: every 30 seconds it checks the schedule stored in
 * the databroker and starts charging when it is due. It runs only while the app process lives.
 * Delete this class (and its line in AppContainer) when a real provider takes over.
 */
class ChargeScheduleRunner(
    private val source: KuksaEnergySource,
    private val repository: VehicleEnergyRepository,
    private val scope: CoroutineScope,
    private val now: () -> LocalDateTime = { LocalDateTime.now() }
) {
    private var job: Job? = null

    // The start we already handled: its day and its time. A new time on the same day counts as a new
    // start. A start that was stopped by hand stays stopped, because its day and time are the same.
    private var lastHandledStart: LocalDateTime? = null

    fun start() {
        if (job?.isActive == true) return
        job = scope.launch {
            while (isActive) {
                try {
                    checkOnce()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Schedule check failed: ${e.message}")
                }
                delay(CHECK_INTERVAL_MS)
            }
        }
    }

    private suspend fun checkOnce() {
        val signals = source.readScheduleRunnerSignals() ?: return
        val schedule = signals.take(3).toChargeSchedule()
        if (!schedule.enabled) return

        val cableConnected = (signals.getOrNull(3) as? KuksaValue.BooleanValue)?.value == true
        val charging = (signals.getOrNull(4) as? KuksaValue.BooleanValue)?.value == true ||
                (signals.getOrNull(5) as? KuksaValue.Text)?.value.equals("CHARGING", ignoreCase = true)

        val startDay = dueStartDay(schedule, now()) ?: return
        val startMoment = LocalDateTime.of(startDay, schedule.startTime)
        if (startMoment == lastHandledStart) return

        when {
            // Already charging: nothing to start, and later stops by the user stay stopped.
            charging -> lastHandledStart = startMoment
            // No cable yet: keep checking until the window ends.
            !cableConnected -> Log.d(TAG, "Charging is due, but the cable is not connected")
            else -> {
                Log.d(TAG, "Starting the scheduled charging ($startMoment)")
                repository.startCharging()
                lastHandledStart = startMoment
            }
        }
    }

    /** The day whose start is due right now, or null. Yesterday counts, for windows that cross midnight. */
    private fun dueStartDay(schedule: ChargeSchedule, now: LocalDateTime): LocalDate? {
        val today = now.toLocalDate()
        return listOf(today, today.minusDays(1)).firstOrNull { day ->
            if (day.dayOfWeek !in schedule.days) return@firstOrNull false
            val start = LocalDateTime.of(day, schedule.startTime)
            !now.isBefore(start) && now.isBefore(start.plus(START_WINDOW))
        }
    }
}