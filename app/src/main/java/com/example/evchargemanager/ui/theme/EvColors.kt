package com.example.evchargemanager.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Single source of truth for the colors used across the charging UI.
 * Previously every dialog declared its own (slightly different) private copies.
 */
object EvColors {

    // Screen / dialog surfaces
    val ScreenBackground = Color(0xFFE9EDF2)
    val DialogBackground = Color(0xFFF0F1F7)
    val SectionSurface = Color(0xFFF8F8FB)
    val FieldGrey = Color(0xFFE1E4EA)
    val Divider = Color(0xFFD9DDE6)

    // Text
    val TextPrimary = Color(0xFF08090C)
    val TextSecondary = Color(0xFF536078)

    // Buttons
    val ButtonPrimary = Color(0xFF08090C)
    val OnButtonPrimary = Color.White
    val ButtonSecondary = Color(0xFFD5D9E0)
    val OnButtonSecondary = TextPrimary

    // Charging green
    val ChargingGreen = Color(0xFF00A94F)
    val ChargingGreenBright = Color(0xFF00C66B)
    val ChargingGreenContainer = Color(0xFFD8F4E6)

    // Controls
    val SliderTrack = Color(0xFFC9CED9)
    val SliderTick = Color(0xFF778196)
    val RadioOutline = Color(0xFF7B8497)
    val SwitchOffTrack = Color(0xFF9DA3AE)

    val Purple80 = Color(0xFFD0BCFF)
    val PurpleGrey80 = Color(0xFFCCC2DC)
    val Pink80 = Color(0xFFEFB8C8)

    val Purple40 = Color(0xFF6650a4)
    val PurpleGrey40 = Color(0xFF625b71)
    val Pink40 = Color(0xFF7D5260)
}
