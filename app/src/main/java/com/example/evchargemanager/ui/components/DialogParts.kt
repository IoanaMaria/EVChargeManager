package com.example.evchargemanager.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evchargemanager.R
import com.example.evchargemanager.ui.theme.EvColors
import androidx.compose.foundation.layout.offset

/**
 * Header with the "×" close button.
 * - with a [title]: "×" on the left, title centered
 * - without a title: "×" on the right
 */
@Composable
fun DialogHeader(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    height: Dp = 40.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        // Square tap area, with the "×" centered in it
        Box(
            modifier = Modifier
                .align(if (title != null) Alignment.CenterStart else Alignment.CenterEnd)
                .offset(x = if (title != null) (-8).dp else 8.dp)   // keeps the "×" lined up with the content edge
                .size(height)
                .clickable(onClickLabel = "Close", onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "×",
                fontSize = 40.sp,
                lineHeight = 40.sp,
                color = if (title != null) EvColors.TextPrimary else EvColors.TextSecondary
            )
        }

        if (title != null) {
            Text(
                text = title,
                modifier = Modifier.align(Alignment.Center),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = EvColors.TextPrimary
            )
        }
    }
}

/** Rounded light-grey block used to group rows inside a dialog. */
@Composable
fun DialogSection(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(EvColors.SectionSurface, RoundedCornerShape(cornerRadius))
            .padding(contentPadding),
        content = content
    )
}

/**
 * "ⓘ" icon + text. With a [title] the icon aligns to the top,
 * otherwise it is centered against the text.
 */
@Composable
fun DialogInfoRow(
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    iconSize: Dp = 16.dp
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = if (title != null) Alignment.Top else Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_info),
            contentDescription = null,
            tint = EvColors.TextSecondary,
            modifier = Modifier.size(iconSize)
        )

        Spacer(Modifier.width(10.dp))

        Column {
            if (title != null) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = EvColors.TextPrimary
                )
            }
            Text(
                text = text,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                color = EvColors.TextSecondary
            )
        }
    }
}

/** Multi-colour drawable (tint disabled so the original colours are kept). */
@Composable
fun DialogIcon(
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier.size(64.dp)
) {
    Icon(
        painter = painterResource(id = iconRes),
        contentDescription = null,
        tint = Color.Unspecified,
        modifier = modifier
    )
}

/** Bold, centered title used by the message-style dialogs. */
@Composable
fun DialogHeading(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 20.sp
) {
    Text(
        text = text,
        modifier = modifier,
        fontSize = fontSize,
        lineHeight = fontSize * 1.2f,
        fontWeight = FontWeight.Bold,
        color = EvColors.TextPrimary,
        textAlign = TextAlign.Center
    )
}

/** Secondary, centered description used by the message-style dialogs. */
@Composable
fun DialogMessage(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 13.sp,
    lineHeight: TextUnit = 19.sp
) {
    Text(
        text = text,
        modifier = modifier,
        fontSize = fontSize,
        lineHeight = lineHeight,
        color = EvColors.TextSecondary,
        textAlign = TextAlign.Center
    )
}
