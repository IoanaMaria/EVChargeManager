package com.example.evchargemanager.ui.charging.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evchargemanager.ui.components.DialogButtonRow
import com.example.evchargemanager.ui.components.DialogHeader
import com.example.evchargemanager.ui.components.DialogInfoRow
import com.example.evchargemanager.ui.components.DialogSection
import com.example.evchargemanager.ui.components.EvDialog
import com.example.evchargemanager.ui.components.EvDialogSurface
import com.example.evchargemanager.ui.theme.EvColors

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
    EvDialog(onDismissRequest = onDismissRequest) {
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

    EvDialogSurface(
        widthFraction = 0.55f,
        maxHeight = 400.dp
    ) {
        DialogHeader(
            title = "Charge Limit",
            onClose = onDismissRequest,
            height = 26.dp
        )

        Spacer(Modifier.height(7.dp))

        // Description
        Text(
            text = "Set the maximum charge level for your battery.\n" +
                    "Charging will stop automatically when the selected limit is reached.",
            fontSize = 11.sp,
            lineHeight = 13.sp,
            color = EvColors.TextSecondary
        )

        Spacer(Modifier.height(14.dp))

        // Selected charge percentage
        Text(
            text = "$selectedLimit%",
            fontSize = 22.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Bold,
            color = EvColors.TextPrimary
        )

        Text(
            text = "Recommended for daily use",
            fontSize = 11.sp,
            color = EvColors.TextSecondary
        )

        Spacer(Modifier.height(10.dp))

        // Visual slider (not interactive)
        ChargeLimitSlider(selectedLimit)

        Spacer(Modifier.height(10.dp))

        // Charge limit options
        DialogSection(cornerRadius = 14.dp) {

            ChargeLimitOption(
                title = "50–80%",
                description = "Recommended for daily driving",
                selected = selectedLimit == 80,
                badge = "Best for battery health",
                onClick = { selectedLimit = 80 }
            )

            HorizontalDivider(color = EvColors.Divider)

            ChargeLimitOption(
                title = "90%",
                description = "Recommended for long trips",
                selected = selectedLimit == 90,
                onClick = { selectedLimit = 90 }
            )

            HorizontalDivider(color = EvColors.Divider)

            ChargeLimitOption(
                title = "100%",
                description = "Use for maximum range (e.g., before a road trip)",
                selected = selectedLimit == 100,
                onClick = { selectedLimit = 100 }
            )
        }

        Spacer(Modifier.height(8.dp))

        // Battery health information
        DialogInfoRow(
            text = "Keeping your charge limit at 80% can help extend battery\n" +
                    "lifespan over time.",
            iconSize = 18.dp
        )

        // Minimum gap, then any leftover height goes here so the buttons sit at the bottom
        Spacer(Modifier.height(8.dp))
        Spacer(Modifier.weight(1f))

        // Footer buttons
        DialogButtonRow(
            secondaryText = "Cancel",
            onSecondaryClick = onDismissRequest,
            primaryText = "Save",
            onPrimaryClick = { onConfirm(selectedLimit) }
        )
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
            val progress = (selectedLimit - 50) / 50f
            val thumbPosition = (maxWidth - 14.dp) * progress

            // Background horizontal line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(EvColors.SliderTrack)
            )

            // Green active line
            Box(
                modifier = Modifier
                    .width(thumbPosition)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(EvColors.ChargingGreenBright)
            )

            // Slider thumb (14dp wide, so offset by half = 7dp to center it)
            Box(
                modifier = Modifier
                    .offset(x = thumbPosition - 7.dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(EvColors.TextPrimary),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(androidx.compose.ui.graphics.Color.White)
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
                                .background(EvColors.SliderTick)
                        )

                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = if (index == 3) FontWeight.Bold else FontWeight.Normal,
                            color = if (index == 3) EvColors.TextPrimary else EvColors.TextSecondary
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
                color = EvColors.TextPrimary
            )

            Text(
                text = description,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                color = EvColors.TextSecondary
            )
        }

        if (badge != null) {
            Text(
                text = badge,
                modifier = Modifier
                    .background(
                        EvColors.ChargingGreenContainer,
                        RoundedCornerShape(20.dp)
                    )
                    .padding(
                        horizontal = 10.dp,
                        vertical = 3.dp
                    ),
                fontSize = 10.sp,
                color = EvColors.ChargingGreen
            )

            Spacer(Modifier.width(10.dp))
        }

        // Static radio indicator
        Box(
            modifier = Modifier
                .size(16.dp)
                .border(
                    width = 1.5.dp,
                    color = if (selected) EvColors.TextPrimary else EvColors.RadioOutline,
                    shape = CircleShape
                )
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(EvColors.TextPrimary, CircleShape)
                )
            }
        }
    }
}
