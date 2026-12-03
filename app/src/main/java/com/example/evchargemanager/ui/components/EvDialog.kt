package com.example.evchargemanager.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.evchargemanager.ui.theme.EvColors
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

/**
 * The dialog window. Needed only at runtime, never in a @Preview
 * (Dialog windows don't render well in previews).
 */
@Composable
fun EvDialog(
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        content = content
    )
}

/**
 * The dialog card: rounded surface + padded column.
 * Previews call this (through each dialog's *Content function) directly.
 */
@Composable
fun EvDialogSurface(
    modifier: Modifier = Modifier,
    widthFraction: Float = 0.5f,
    maxWidth: Dp = 450.dp,
    maxHeight: Dp = Dp.Unspecified,
    cornerRadius: Dp = 16.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit
) {
    val base = LocalDensity.current
    // Only text (sp) gets bigger; dp sizes and the card's height stay the same
    CompositionLocalProvider(
        LocalDensity provides Density(base.density, base.fontScale * 1.25f)
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth(widthFraction)
                .widthIn(max = maxWidth)
                .heightIn(max = maxHeight),
            shape = RoundedCornerShape(cornerRadius),
            color = EvColors.DialogBackground,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                horizontalAlignment = horizontalAlignment,
                content = content
            )
        }
    }
}
