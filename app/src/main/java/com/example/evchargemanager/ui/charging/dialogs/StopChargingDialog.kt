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
fun StopChargingDialog(
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit
) {
    EvDialog(onDismissRequest = onDismissRequest) {
        StopChargingDialogContent(
            onConfirm = onConfirm,
            onDismissRequest = onDismissRequest
        )
    }
}

@Composable
private fun StopChargingDialogContent(
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit
) {
    MessageDialogContent(
        onDismissRequest = onDismissRequest,
        title = "Stop Charging",
        iconRes = R.drawable.ic_stop_charging,
        iconSize = DpSize(120.dp, 110.dp),
        iconSlotHeight = 110.dp,
        heading = "Are you sure you want to stop charging?",
        headingFontSize = 16.sp,
        message = "Charging will stop now. You can resume charging\n" +
                "at any time by tapping Start Charging.",
        secondaryText = "Cancel",
        primaryText = "Stop Charging",
        onPrimaryClick = onConfirm
    )
}

@Preview(showBackground = true, widthDp = 1100, heightDp = 850)
@Composable
private fun StopChargingDialogPreview() {
    StopChargingDialogContent(
        onConfirm = {},
        onDismissRequest = {}
    )
}
