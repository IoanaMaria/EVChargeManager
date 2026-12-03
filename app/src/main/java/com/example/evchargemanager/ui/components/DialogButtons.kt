package com.example.evchargemanager.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evchargemanager.ui.theme.EvColors

/** The three button sizes the dialogs use. */
enum class DialogButtonSize(
    val height: Dp,
    val fontSize: TextUnit,
    val cornerRadius: Dp,
    val spacing: Dp
) {
    Compact(height = 48.dp, fontSize = 13.sp, cornerRadius = 12.dp, spacing = 14.dp),
    Medium(height = 52.dp, fontSize = 14.sp, cornerRadius = 10.dp, spacing = 14.dp),
    Large(height = 56.dp, fontSize = 16.sp, cornerRadius = 12.dp, spacing = 16.dp)
}

/** Secondary (grey) + primary (black) button pair at the bottom of a dialog. */
@Composable
fun DialogButtonRow(
    secondaryText: String,
    onSecondaryClick: () -> Unit,
    primaryText: String,
    onPrimaryClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: DialogButtonSize = DialogButtonSize.Compact,
    primaryEnabled: Boolean = true
) {
    val shape = RoundedCornerShape(size.cornerRadius)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(size.spacing)
    ) {
        Button(
            onClick = onSecondaryClick,
            modifier = Modifier
                .weight(1f)
                .height(size.height),
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = EvColors.ButtonSecondary,
                contentColor = EvColors.OnButtonSecondary
            ),
            contentPadding = PaddingValues(4.dp)
        ) {
            Text(
                text = secondaryText,
                fontSize = size.fontSize,
                fontWeight = FontWeight.Medium
            )
        }

        Button(
            onClick = onPrimaryClick,
            enabled = primaryEnabled,
            modifier = Modifier
                .weight(1f)
                .height(size.height),
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = EvColors.ButtonPrimary,
                contentColor = EvColors.OnButtonPrimary,
                disabledContainerColor = EvColors.ButtonPrimary.copy(alpha = 0.3f),
                disabledContentColor = EvColors.OnButtonPrimary.copy(alpha = 0.7f)
            ),
            contentPadding = PaddingValues(4.dp)
        ) {
            Text(
                text = primaryText,
                fontSize = size.fontSize,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
