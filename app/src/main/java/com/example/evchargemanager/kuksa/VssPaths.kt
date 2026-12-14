package com.example.evchargemanager.kuksa

/** The VSS signal paths. This is the only file that contains these strings. */
object VssPaths {
    private const val BATTERY = "Vehicle.Powertrain.TractionBattery"
    private const val CHARGING = "$BATTERY.Charging"
    private const val APP = "Vehicle.ChargeManager"

    // Standard VSS
    const val STATE_OF_CHARGE = "$BATTERY.StateOfCharge.Current"
    const val CURRENT_POWER = "$BATTERY.CurrentPower"
    const val RANGE = "$BATTERY.Range"
    const val IS_CHARGING = "$CHARGING.IsCharging"
    const val CABLE_CONNECTED = "$CHARGING.IsChargingCableConnected"
    const val CHARGE_LIMIT = "$CHARGING.ChargeLimit"
    const val START_STOP = "$CHARGING.StartStopCharging"
    const val TIME_TO_COMPLETE = "$CHARGING.TimeToComplete"
    const val TIMER_MODE = "$CHARGING.Timer.Mode"
    const val TIMER_TIME = "$CHARGING.Timer.Time"

    // Custom signals of this app
    const val STATE = "$APP.State"
    const val SCHEDULE_ENABLED = "$APP.Schedule.Enabled"
    const val SCHEDULE_START_TIME = "$APP.Schedule.StartTime"
    const val SCHEDULE_DAYS = "$APP.Schedule.Days"
    const val SESSION_STARTED_AT = "$APP.Session.StartedAt"
    const val SESSION_DURATION = "$APP.Session.Duration"
    const val SESSION_ENERGY_ADDED = "$APP.Session.EnergyAdded"
    const val SESSION_AVERAGE_POWER = "$APP.Session.AveragePower"

    val all = listOf(
        STATE_OF_CHARGE, CURRENT_POWER, RANGE, IS_CHARGING, CABLE_CONNECTED, CHARGE_LIMIT,
        START_STOP, TIME_TO_COMPLETE, TIMER_MODE, TIMER_TIME,
        STATE, SCHEDULE_ENABLED, SCHEDULE_START_TIME, SCHEDULE_DAYS,
        SESSION_STARTED_AT, SESSION_DURATION, SESSION_ENERGY_ADDED, SESSION_AVERAGE_POWER
    )
}