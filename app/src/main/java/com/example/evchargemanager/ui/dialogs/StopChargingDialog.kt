
package com.example.evchargemanager.ui.dialogs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material3.*
import androidx.compose.ui.res.painterResource
import com.example.evchargemanager.R

private val DialogBackground = Color(0xFFF0F1F7)
private val DialogText = Color(0xFF111111)
private val SecondaryText = Color(0xFF626B7A)
//private val StopRed = Color(0xFFFF4050)

@Composable
fun StopChargingDialog(
    onDismissRequest: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        StopChargingDialogContent(
            onDismissRequest = onDismissRequest
        )
    }
}

@Composable
private fun StopChargingDialogContent(
    onDismissRequest: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth(0.55f)
            .widthIn(max = 500.dp),
        shape = RoundedCornerShape(12.dp),
        color = DialogBackground,
        shadowElevation = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 18.dp,
                    end = 18.dp,
                    top = 12.dp,
                    bottom = 18.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Header
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "×",
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 2.dp)
                        .clickable { onDismissRequest() },
                    fontSize = 28.sp,
                    color = SecondaryText
                )

                Text(
                    text = "Stop Charging",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DialogText
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Icon(
                painter = painterResource(id = R.drawable.ic_stop_charging),
                contentDescription = null,
                tint = Color.Unspecified,   // required, otherwise Compose paints it a single colour
                modifier = Modifier.size(width = 100.dp, height = 90.dp)
            )
            /*
            // Charging icon with pause indicator
            Box(
                modifier = Modifier.size(76.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .border(
                            width = 2.dp,
                            color = StopRed,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "ϟ",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = StopRed
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(StopRed),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Ⅱ",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            */
            Spacer(modifier = Modifier.height(16.dp))

            // Confirmation question
            Text(
                text = "Are you sure you want to stop charging?",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DialogText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Description
            Text(
                text = "Charging will stop now. You can resume charging\nat any time by tapping Start Charging.",
                fontSize = 13.sp,
                color = SecondaryText,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Footer buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Button(
                    onClick = onDismissRequest,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD5D9E0),
                        contentColor = DialogText
                    ),
                    contentPadding = PaddingValues(4.dp)
                ) {
                    Text(
                        text = "Cancel",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Button(
                    onClick = { },
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(4.dp)
                ) {
                    Text(
                        text = "Stop Charging",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    widthDp = 1100,
    heightDp = 850
)
@Composable
private fun StopChargingDialogPreview() {
    StopChargingDialogContent(
        onDismissRequest = {}
    )
}
