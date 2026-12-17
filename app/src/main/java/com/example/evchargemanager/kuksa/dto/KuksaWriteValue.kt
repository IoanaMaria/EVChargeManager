package com.example.evchargemanager.kuksa.dto

/** A value the app sends to the databroker, with the exact protobuf type of the signal. */
sealed interface KuksaWriteValue {
    data class Uint32(val value: Int) : KuksaWriteValue      // ChargeLimit (uint8 is sent as uint32)
    data class Text(val value: String) : KuksaWriteValue     // StartStopCharging, Schedule.StartTime
    data class BooleanValue(val value: Boolean) : KuksaWriteValue   // Schedule.Enabled
    data class FloatValue(val value: Float) : KuksaWriteValue
    data class TextList(val value: List<String>) : KuksaWriteValue  // Schedule.Days
}