package com.example.evchargemanager.kuksa.dto

/** Typed domain values keep protobuf details outside the Compose UI. */
sealed interface KuksaValue {
    data class Text(val value: String) : KuksaValue
    data class BooleanValue(val value: Boolean) : KuksaValue
    data class NumberValue(val value: Double) : KuksaValue
    data class TextList(val value: List<String>) : KuksaValue
    data object NotAvailable : KuksaValue
}
