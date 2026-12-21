package com.codelabs.platform.uikit.compose.ui.atoms.button

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codelabs.platform.uikit.compose.enums.IconsGravity
import com.codelabs.platform.uikit.compose.theme.UiKitTheme

@Composable
fun PrimaryButton(
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
    shape: RoundedCornerShape = MaterialTheme.shapes.medium as? RoundedCornerShape ?: RoundedCornerShape(12.dp),
    text: String,
    icon: Int? = null,
    iconTint: Int? = null,
    iconsGravity: IconsGravity? = null,
    expandIconContent: Boolean = false,
    iconHorizontalAlignment: Arrangement.Horizontal = Arrangement.Center,
    isLoading: Boolean = false,
    onClick: () -> Unit,
) {
    PrimaryButton(
        text = text,
        loadingText = text,
        onClick = onClick,
        modifier = modifier,
        isEnabled = isEnabled,
        isLoading = isLoading,
        shape = shape,
        icon = icon,
        iconTint = iconTint?.let { Color(it) } ?: Color.Unspecified,
        iconsGravity = iconsGravity,
        expandIconContent = expandIconContent && iconsGravity != null,
        iconHorizontalAlignment = iconHorizontalAlignment,
    )
}

@Composable
fun PrimaryButton(
    text: String,
    loadingText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
    isLoading: Boolean = false,
    shape: Shape = MaterialTheme.shapes.medium,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    @DrawableRes icon: Int? = null,
    iconTint: Color = Color.Unspecified,
    iconsGravity: IconsGravity? = null,
    expandIconContent: Boolean = false,
    iconHorizontalAlignment: Arrangement.Horizontal = Arrangement.Center,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = UiKitTheme.spacing.minimumTouchTarget),
        enabled = isEnabled && !isLoading,
        shape = shape,
        colors = colors,
    ) {
        val gap = UiKitTheme.spacing.inlineGap
        val contentColor = LocalContentColor.current
        val buttonIcon: (@Composable () -> Unit)? = icon?.let { resource ->
            {
                Icon(
                    painter = painterResource(resource),
                    contentDescription = null,
                    tint = if (iconTint == Color.Unspecified) contentColor else iconTint,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Row(
            modifier = if (expandIconContent) Modifier.fillMaxWidth() else Modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = iconHorizontalAlignment,
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = contentColor, strokeWidth = 2.dp)
                Spacer(Modifier.width(gap))
                Text(
                    loadingText,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.labelLarge,
                )
            } else {
                val iconAtEnd = iconsGravity == IconsGravity.ICON_GRAVITY_TEXT_END
                if (!iconAtEnd && buttonIcon != null) {
                    buttonIcon()
                    Spacer(Modifier.width(gap))
                }
                Text(text, style = MaterialTheme.typography.labelLarge)
                if (iconAtEnd && buttonIcon != null) {
                    Spacer(Modifier.width(gap))
                    buttonIcon()
                }
            }
        }
    }
}

@Preview
@Composable
private fun PrimaryButtonPreview() {
    var isLoading by remember { mutableStateOf(false) }

    PrimaryButton(
        text = "Primary Button",
        onClick = {
            isLoading = true
        },
        isLoading = isLoading
    )
}
