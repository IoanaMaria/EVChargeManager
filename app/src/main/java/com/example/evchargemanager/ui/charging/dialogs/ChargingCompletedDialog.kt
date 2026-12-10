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
fun ChargingCompletedDialog(
    onDismissRequest: () -> Unit
) {
    EvDialog(onDismissRequest = onDismissRequest) {
        ChargingCompletedDialogContent(
            onDismissRequest = onDismissRequest
        )
    }
}

@Composable
private fun ChargingCompletedDialogContent(
    onDismissRequest: () -> Unit
) {
    MessageDialogContent(
        onDismissRequest = onDismissRequest,
        iconRes = R.drawable.ic_charge_complete,
        iconSize = DpSize(120.dp, 110.dp),
        iconSlotHeight = 110.dp,
        heading = "Charging completed",
        headingFontSize = 30.sp,
        message = "Your vehicle has reached the set charge limit.\n" +
                "You can now unplug the charging cable.",
        secondaryText = "Close",
        primaryText = "OK",
        onPrimaryClick = onDismissRequest
    )
}

@Preview(showBackground = true, widthDp = 1100, heightDp = 850)
@Composable
private fun ChargingCompletedDialogPreview() {
    ChargingCompletedDialogContent(
        onDismissRequest = {}
    )
}
