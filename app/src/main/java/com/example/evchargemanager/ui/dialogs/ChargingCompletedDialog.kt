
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.*
import androidx.compose.ui.res.painterResource
import com.example.evchargemanager.R

private val DialogBackground = Color(0xFFF0F1F7)
private val DialogText = Color(0xFF08090C)
private val SecondaryText = Color(0xFF536078)
//private val SuccessGreen = Color(0xFF00B52A)

@Composable
fun ChargingCompletedDialog(
    onDismissRequest: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        ChargingCompletedDialogContent(
            onDismissRequest = onDismissRequest
        )
    }
}

@Composable
private fun ChargingCompletedDialogContent(
    onDismissRequest: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth(0.40f)
            .widthIn(max = 400.dp),
        shape = RoundedCornerShape(16.dp),
        color = DialogBackground,
        shadowElevation = 12.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 8.dp,
                    bottom = 12.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Header with working close button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
            ) {
                Text(
                    text = "×",
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .clickable {
                            onDismissRequest()
                        },
                    fontSize = 28.sp,
                    lineHeight = 32.sp,
                    color = SecondaryText
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            /*
            // Green success icon
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(SuccessGreen),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✓",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.White
                )
            }*/

            Icon(
                painter = painterResource(id = R.drawable.ic_charge_complete),
                contentDescription = null,
                tint = Color.Unspecified,   // keeps the green circle and white check
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Dialog title
            Text(
                text = "Charging completed",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DialogText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Description
            Text(
                text = "Your vehicle has reached the set charge limit.\n" +
                        "You can now unplug the charging cable.",
                fontSize = 14.sp,
                lineHeight = 22.sp,
                color = SecondaryText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Footer buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Close button
                Button(
                    onClick = onDismissRequest,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD5D9E0),
                        contentColor = DialogText
                    ),
                    contentPadding = PaddingValues(4.dp)
                ) {
                    Text(
                        text = "Close",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // OK button
                Button(
                    onClick = onDismissRequest,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF08090C),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(4.dp)
                ) {
                    Text(
                        text = "OK",
                        fontSize = 16.sp,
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
private fun ChargingCompletedDialogPreview() {
    ChargingCompletedDialogContent(
        onDismissRequest = {}
    )
}
