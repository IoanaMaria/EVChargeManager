package com.example.evchargemanager.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp

/**
 * Shared layout for the icon + heading + message + two buttons dialogs
 * (Stop Charging, Charging Completed, Charging Interrupted).
 *
 * Width, padding, header height, icon slot, text line heights and button size are
 * fixed here, so every dialog built on it has exactly the same size as long as the
 * heading is one line and the message is two lines.
 */
@Composable
fun MessageDialogContent(
    onDismissRequest: () -> Unit,
    @DrawableRes iconRes: Int,
    heading: String,
    message: String,
    secondaryText: String,
    primaryText: String,
    onPrimaryClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,                       // header title; null = only the "×" on the right
    iconSize: DpSize = DpSize(64.dp, 64.dp),     // drawn size, always centered in a 90dp slot
    iconSlotHeight: Dp = 90.dp,
    headingFontSize: TextUnit = 20.sp
) {
    EvDialogSurface(
        modifier = modifier,
        widthFraction = 0.40f,
        maxWidth = 320.dp,
        cornerRadius = 12.dp,
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val topGap = if (title != null) 20.dp else 6.dp
        val extraBelow = 20.dp - topGap      // the space taken from above goes below, so heights stay equal

        DialogHeader(title = title, onClose = onDismissRequest)

        Spacer(Modifier.height(topGap))

        Box(
            Modifier.height(iconSlotHeight),
            contentAlignment = Alignment.Center
        ) {
            DialogIcon(iconRes = iconRes, modifier = Modifier.size(iconSize))
        }

        Spacer(Modifier.height(16.dp))

        DialogHeading(text = heading, fontSize = headingFontSize)

        Spacer(Modifier.height(16.dp + extraBelow))

        DialogMessage(text = message)

        Spacer(Modifier.height(24.dp))

        DialogButtonRow(
            secondaryText = secondaryText,
            onSecondaryClick = onDismissRequest,
            primaryText = primaryText,
            onPrimaryClick = onPrimaryClick,
            size = DialogButtonSize.Medium
        )
    }
}
