package com.example.evchargemanager.domain.model

import java.time.DayOfWeek
import java.time.LocalTime

/** When the vehicle should start charging once plugged in. */
data class ChargeSchedule(
    val enabled: Boolean,
    val startTime: LocalTime,
    val days: Set<DayOfWeek>
) {
    companion object {
        val Default = ChargeSchedule(
            enabled = false,
            startTime = LocalTime.of(23, 0),
            days = setOf(
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY
            )
        )
    }
}
