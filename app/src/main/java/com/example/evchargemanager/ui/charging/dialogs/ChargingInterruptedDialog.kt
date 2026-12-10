package com.example.evchargemanager.ui.charging.dialogs

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evchargemanager.R
import com.example.evchargemanager.ui.components.EvDialog
import com.example.evchargemanager.ui.components.MessageDialogContent

@Composable
fun ChargingInterruptedDialog(
    onRetry: () -> Unit,
    onDismissRequest: () -> Unit
) {
    EvDialog(onDismissRequest = onDismissRequest) {
        ChargingInterruptedDialogContent(
            onRetry = onRetry,
            onDismissRequest = onDismissRequest
        )
    }
}

@Composable
private fun ChargingInterruptedDialogContent(
    onRetry: () -> Unit,
    onDismissRequest: () -> Unit
) {
    MessageDialogContent(
        onDismissRequest = onDismissRequest,
        iconRes = R.drawable.ic_charging_interrupted,
        iconSize = DpSize(120.dp, 110.dp),
        iconSlotHeight = 110.dp,
        heading = "Charging interrupted",
        headingFontSize = 30.sp,
        message = "Unable to continue charging.\n" +
                "Please check the charging cable and power supply.",
        secondaryText = "Close",
        primaryText = "Retry",
        onPrimaryClick = onRetry
    )
}

@Preview(showBackground = true, widthDp = 1100, heightDp = 850)
@Composable
private fun ChargingInterruptedDialogPreview() {
    ChargingInterruptedDialogContent(
        onRetry = {},
        onDismissRequest = {}
    )
}
