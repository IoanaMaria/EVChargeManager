package com.example.evchargemanager.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.res.painterResource
import com.example.evchargemanager.R
import androidx.compose.runtime.*

private val ChargeGreen = Color(0xFF00C66B)
private val DialogText = Color(0xFF08090C)
private val SecondaryText = Color(0xFF536078)
private val BorderGrey = Color(0xFFD9DDE6)

@Preview(showBackground = true, widthDp = 1100, heightDp = 850)
@Composable
fun ChargeLimitDialogPreview() {
    ChargeLimitDialogContent(
        currentLimit = 80,
        onConfirm = {},
        onDismissRequest = {}
    )
}

@Composable
fun ChargeLimitDialog(
    currentLimit: Int,
    onConfirm: (Int) -> Unit,
    onDismissRequest: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        ChargeLimitDialogContent(
            currentLimit = currentLimit,
            onConfirm = onConfirm,
            onDismissRequest = onDismissRequest
        )
    }
}

@Composable
private fun ChargeLimitDialogContent(
    currentLimit: Int,
    onConfirm: (Int) -> Unit,
    onDismissRequest: () -> Unit
) {
    // user's temporary limit selection
    var selectedLimit by remember(currentLimit) {
        mutableIntStateOf(currentLimit)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth(0.55f)
            .widthIn(max = 450.dp)
            .heightIn(max = 400.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF0F1F7),
        shadowElevation = 12.dp
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 18.dp,
                vertical = 8.dp
            )
        ) {

            // Title and close icon
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
            ) {
                Text(
                    text = "×",
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .clickable { onDismissRequest() },
                    fontSize = 26.sp,
                    color = DialogText
                )

                Text(
                    text = "Charge Limit",
                    modifier = Modifier.align(Alignment.Center),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DialogText
                )
            }

            Spacer(Modifier.height(7.dp))

            // Description
            Text(
                text = "Set the maximum charge level for your battery.\n" +
                        "Charging will stop automatically when the selected limit is reached.",
                fontSize = 11.sp,
                lineHeight = 13.sp,
                color = SecondaryText
            )

            Spacer(Modifier.height(14.dp))

            // Selected charge percentage
            Text(
                text = "$selectedLimit%",
                fontSize = 22.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DialogText
            )

            Text(
                text = "Recommended for daily use",
                fontSize = 11.sp,
                color = SecondaryText
            )

            Spacer(Modifier.height(10.dp))

            // Visual slider (not interactive)
            ChargeLimitSlider(selectedLimit)

            Spacer(Modifier.height(10.dp))

            // Charge limit options
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color(0xFFF8F8FB),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 14.dp)
            ) {

                // 50–80% option
                ChargeLimitOption(
                    title = "50–80%",
                    description = "Recommended for daily driving",
                    selected = selectedLimit == 80,
                    badge = "Best for battery health",
                    onClick = { selectedLimit = 80 }
                )

                HorizontalDivider(color = BorderGrey)

                // 90% option
                ChargeLimitOption(
                    title = "90%",
                    description = "Recommended for long trips",
                    selected = selectedLimit == 90,
                    onClick = { selectedLimit = 90 }
                )

                HorizontalDivider(color = BorderGrey)

                // 100% option
                ChargeLimitOption(
                    title = "100%",
                    description = "Use for maximum range (e.g., before a road trip)",
                    selected = selectedLimit == 100,
                    onClick = { selectedLimit = 100 }
                )
            }

            Spacer(Modifier.height(8.dp))

            // Battery health information
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    painter = painterResource(id = R.drawable.ic_info),
                    contentDescription = null,
                    tint = SecondaryText,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = "Keeping your charge limit at 80% can help extend battery\n" +
                            "lifespan over time.",
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    color = SecondaryText
                )
            }

            Spacer(Modifier.height(8.dp))

            // Footer buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                TextButton(
                    onClick = onDismissRequest,
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = Color(0xFFDDE0E8),
                        contentColor = DialogText
                    )
                ) {
                    Text(
                        "Cancel",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Button(
                    onClick = { onConfirm(selectedLimit) },
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF08090C),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        "Save",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun ChargeLimitSlider(selectedLimit: Int) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            //val thumbPosition = maxWidth * 0.60f
            val progress = (selectedLimit - 50) / 50f
            val thumbPosition = maxWidth * progress

            // Background horizontal line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFC9CED9))
            )

            // Green active line
            Box(
                modifier = Modifier
                    .width(thumbPosition)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(ChargeGreen)
            )

            // Slider thumb
            Box(
                modifier = Modifier
                    .offset(x = thumbPosition - 8.dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(DialogText),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }

        // Percentage labels and small vertical marks
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("50%", "60%", "70%", "80%", "90%", "100%")
                .forEachIndexed { index, label ->

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Small line directly below the slider
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(5.dp)
                                .background(Color(0xFF778196))
                        )

                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = if (index == 3)
                                FontWeight.Bold
                            else
                                FontWeight.Normal,
                            color = if (index == 3)
                                DialogText
                            else
                                SecondaryText
                        )
                    }
                }
        }
    }
}

// Reusable charge limit option
@Composable
private fun ChargeLimitOption(
    title: String,
    description: String,
    selected: Boolean,
    badge: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 30.dp)
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = DialogText
            )

            Text(
                text = description,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                color = SecondaryText
            )
        }

        if (badge != null) {
            Text(
                text = badge,
                modifier = Modifier
                    .background(
                        Color(0xFFD8F4E6),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(
                        horizontal = 10.dp,
                        vertical = 3.dp
                    ),
                fontSize = 10.sp,
                color = Color(0xFF00A94F)
            )

            Spacer(Modifier.width(10.dp))
        }

        // Static radio indicator
        Box(
            modifier = Modifier
                .size(16.dp)
                .border(
                    width = 1.5.dp,
                    color = if (selected)
                        DialogText
                    else
                        Color(0xFF7B8497),
                    shape = CircleShape
                )
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DialogText, CircleShape)
                )
            }
        }
    }
}
