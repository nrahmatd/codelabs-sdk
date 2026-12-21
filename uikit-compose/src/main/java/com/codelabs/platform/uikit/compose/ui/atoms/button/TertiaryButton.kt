package com.codelabs.platform.uikit.compose.ui.atoms.button

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.compose.enums.IconsGravity
import com.codelabs.platform.uikit.compose.theme.UiKitTheme
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.compose.ui.atoms.LoadingIndicator

@Composable
fun TertiaryButton(
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
    text: String,
    shape: Shape = MaterialTheme.shapes.medium,
    buttonColors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ),
    icon: Int? = null,
    iconTint: Int? = null,
    iconsGravity: IconsGravity? = null,
    expandIconContent: Boolean = false,
    iconHorizontalAlignment: Arrangement.Horizontal = Arrangement.Center,
    isLoading: Boolean = false,
    onClick: () -> Unit,
) {
    Button(
        modifier = modifier
            .heightIn(min = UiKitTheme.spacing.minimumTouchTarget),
        colors = buttonColors,
        shape = shape,
        onClick = onClick,
        enabled = isEnabled && !isLoading
    ) {
        if (isLoading) {
            Box(
                modifier = Modifier.defaultMinSize(minWidth = MaterialTheme.dimens.distance150dp),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator(
                    size = MaterialTheme.dimens.distance36dp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        } else {
            val iconComposable: @Composable (() -> Unit)? = icon?.let {
                {
                    Icon(
                        painter = painterResource(it),
                        tint = iconTint?.let { Color(it) } ?: Color.Unspecified,
                        contentDescription = null
                    )
                }
            }

            when (iconsGravity) {
                IconsGravity.ICON_GRAVITY_TEXT_START,
                IconsGravity.ICON_GRAVITY_TEXT_END -> {
                    Row(
                        modifier = if (expandIconContent) Modifier.fillMaxWidth() else Modifier.wrapContentWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = iconHorizontalAlignment
                    ) {
                        if (iconsGravity == IconsGravity.ICON_GRAVITY_TEXT_START) {
                            iconComposable?.invoke()
                            Spacer(modifier = Modifier.width(MaterialTheme.dimens.distance10dp))
                            Text(
                                style = MaterialTheme.typography.titleMedium,
                                text = text
                            )
                        } else {
                            Text(
                                style = MaterialTheme.typography.titleMedium,
                                text = text
                            )
                            Spacer(modifier = Modifier.width(MaterialTheme.dimens.distance10dp))
                            iconComposable?.invoke()
                        }
                    }
                }

                null -> {
                    iconComposable?.invoke()
                    Spacer(
                        Modifier
                            .size(MaterialTheme.dimens.distance10dp)
                            .takeIf { icon != null }
                            ?: Modifier)
                    Text(
                        style = MaterialTheme.typography.titleMedium,
                        text = text
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun TertiaryButtonPreview() {
    var isLoading by remember { mutableStateOf(false) }

    TertiaryButton(
        text = "Tertiery Button",
        onClick = {
            isLoading = true
        },
        isLoading = isLoading
    )
}
