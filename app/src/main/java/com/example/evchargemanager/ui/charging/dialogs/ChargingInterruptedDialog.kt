package com.example.evchargemanager.ui.charging.dialogs

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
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
        heading = "Charging interrupted",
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
