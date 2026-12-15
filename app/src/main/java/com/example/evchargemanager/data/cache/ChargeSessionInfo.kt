package com.example.evchargemanager.data.cache

import java.time.LocalTime
import kotlin.time.Duration
import java.time.Instant

/** What the "Charging Session" card shows. */
data class ChargeSessionInfo(
    val startedAt: LocalTime? = null,
    val startedAtInstant: Instant? = null,     // new: exact start, for publishing
    val energyAddedKwh: Double = 0.0,
    val duration: Duration = Duration.ZERO,
    val averagePowerKw: Double = 0.0
)