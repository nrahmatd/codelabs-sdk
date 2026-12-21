package com.codelabs.platform.uikit.compose.ui.atoms.button

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.codelabs.platform.uikit.R
import com.codelabs.platform.uikit.compose.enums.IconsGravity
import com.codelabs.platform.uikit.compose.theme.UiKitTheme
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.compose.ui.atoms.LoadingIndicator

@Composable
fun SecondaryButton(
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
    text: String,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
    shape: Shape = MaterialTheme.shapes.medium,
    borderStrokeColor: BorderStroke = BorderStroke(MaterialTheme.dimens.distance1dp, MaterialTheme.colorScheme.primary),
    textColor: Color = MaterialTheme.colorScheme.primary,
    icon: Int? = null,
    iconSize: Dp? = null,
    iconTint: Int? = null,
    iconsGravity: IconsGravity? = null,
    expandIconContent: Boolean = false,
    iconHorizontalAlignment: Arrangement.Horizontal = Arrangement.Center,
    isLoading: Boolean = false,
    onClick: () -> Unit,
) {
    OutlinedButton(
        modifier = modifier
            .heightIn(min = UiKitTheme.spacing.minimumTouchTarget),
        border = borderStrokeColor,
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
            val iconComposable: @Composable (() -> Unit)? = icon?.let { iconRes ->
                {
                    Icon(
                        modifier = iconSize
                            ?.let { Modifier.size(it) }
                            ?: Modifier,
                        painter = painterResource(id = iconRes),
                        tint = iconTint?.let { Color(it) } ?: Color.Unspecified,
                        contentDescription = null
                    )
                }
            }

            val rowModifier = if (expandIconContent) {
                Modifier.fillMaxWidth()
            } else {
                Modifier.wrapContentWidth()
            }

            when (iconsGravity) {
                IconsGravity.ICON_GRAVITY_TEXT_START,
                IconsGravity.ICON_GRAVITY_TEXT_END -> {
                    Row(
                        modifier = rowModifier,
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = iconHorizontalAlignment
                    ) {
                        if (iconsGravity == IconsGravity.ICON_GRAVITY_TEXT_START) {
                            iconComposable?.let {
                                it.invoke()
                                Spacer(
                                    modifier = Modifier.width(
                                        width = MaterialTheme.dimens.distance4dp
                                    )
                                )
                            }
                        }

                        Text(
                            modifier = Modifier
                                .takeIf { expandIconContent }
                                ?.weight(1f)
                                ?: Modifier,
                            text = text,
                            textAlign = TextAlign.Center,
                            style = textStyle,
                            color = textColor
                        )

                        if (iconsGravity == IconsGravity.ICON_GRAVITY_TEXT_END) {
                            iconComposable?.let {
                                Spacer(
                                    modifier = Modifier.width(
                                        width = MaterialTheme.dimens.distance4dp
                                    )
                                )
                                it.invoke()
                            }
                        }
                    }
                }

                null -> {
                    iconComposable?.let {
                        it()
                        Spacer(modifier = Modifier.width(width = MaterialTheme.dimens.distance4dp))
                    }
                    Text(
                        text = text,
                        style = textStyle,
                        color = textColor
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun SecondaryButtonPreview() {
    Column {
        SecondaryButton(
            modifier = Modifier
                .widthIn(min = MaterialTheme.dimens.distance310dp)
                .padding(all = MaterialTheme.dimens.distance16dp),
            text = "Secondary Button",
            onClick = { },
        )

        SecondaryButton(
            modifier = Modifier
                .widthIn(min = MaterialTheme.dimens.distance310dp)
                .padding(all = MaterialTheme.dimens.distance16dp),
            text = "Secondary Button",
            onClick = { },
            isLoading = true,
        )
    }
}

@Preview
@Composable
private fun SecondaryButtonNoIconGravityPreview() {
    Column {
        SecondaryButton(
            modifier = Modifier
                .widthIn(min = MaterialTheme.dimens.distance310dp)
                .padding(all = MaterialTheme.dimens.distance16dp),
            text = "Secondary Button",
            icon = R.drawable.codelabs_uikit_ic_search_grey,
            iconTint = MaterialTheme.colorScheme.primary.toArgb(),
            onClick = { },
            isLoading = true,
        )

        SecondaryButton(
            modifier = Modifier
                .widthIn(min = MaterialTheme.dimens.distance310dp)
                .padding(all = MaterialTheme.dimens.distance16dp),
            text = "Secondary Button",
            icon = R.drawable.codelabs_uikit_ic_search_grey,
            iconTint = MaterialTheme.colorScheme.primary.toArgb(),
            onClick = { },
        )
    }
}

@Preview
@Composable
private fun SecondaryButtonIconTextStartPreview() {
    Column {
        SecondaryButton(
            modifier = Modifier
                .widthIn(min = MaterialTheme.dimens.distance310dp)
                .padding(all = MaterialTheme.dimens.distance16dp),
            text = "Secondary Button",
            icon = R.drawable.codelabs_uikit_ic_search_grey,
            iconTint = MaterialTheme.colorScheme.primary.toArgb(),
            iconsGravity = IconsGravity.ICON_GRAVITY_TEXT_START,
            onClick = { },
            isLoading = true,
        )

        SecondaryButton(
            modifier = Modifier
                .widthIn(min = MaterialTheme.dimens.distance310dp)
                .padding(all = MaterialTheme.dimens.distance16dp),
            text = "Secondary Button",
            icon = R.drawable.codelabs_uikit_ic_search_grey,
            iconTint = MaterialTheme.colorScheme.primary.toArgb(),
            iconsGravity = IconsGravity.ICON_GRAVITY_TEXT_START,
            onClick = { },
        )
    }
}

@Preview
@Composable
private fun SecondaryButtonMaxWidthPreview() {
    Column {
        SecondaryButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = MaterialTheme.dimens.distance16dp),
            text = "Secondary Button",
            onClick = { },
            isLoading = true,
        )

        SecondaryButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = MaterialTheme.dimens.distance16dp),
            text = "Secondary Button",
            onClick = { },
        )
    }
}

@Preview
@Composable
private fun SecondaryButtonMaxWidthIconTextStartPreview() {
    Column {
        SecondaryButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = MaterialTheme.dimens.distance16dp),
            text = "Secondary Button",
            icon = R.drawable.codelabs_uikit_ic_search_grey,
            iconTint = MaterialTheme.colorScheme.primary.toArgb(),
            iconsGravity = IconsGravity.ICON_GRAVITY_TEXT_START,
            onClick = { },
        )

        SecondaryButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = MaterialTheme.dimens.distance16dp),
            text = "Secondary Button",
            icon = R.drawable.codelabs_uikit_ic_search_grey,
            iconTint = MaterialTheme.colorScheme.primary.toArgb(),
            iconsGravity = IconsGravity.ICON_GRAVITY_TEXT_START,
            onClick = { },
            isLoading = true,
        )
    }
}

@Preview
@Composable
private fun SecondaryButtonMaxWidthIconTextEndPreview() {
    Column {
        SecondaryButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = MaterialTheme.dimens.distance16dp),
            text = "Secondary Button",
            icon = R.drawable.codelabs_uikit_ic_search_grey,
            iconTint = MaterialTheme.colorScheme.primary.toArgb(),
            iconsGravity = IconsGravity.ICON_GRAVITY_TEXT_END,
            onClick = { },
        )

        SecondaryButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = MaterialTheme.dimens.distance16dp),
            text = "Secondary Button",
            icon = R.drawable.codelabs_uikit_ic_search_grey,
            iconTint = MaterialTheme.colorScheme.primary.toArgb(),
            iconsGravity = IconsGravity.ICON_GRAVITY_TEXT_END,
            onClick = { },
            isLoading = true,
        )
    }
}

@Preview
@Composable
private fun SecondaryButtonMaxWidthIconExpandedTextStartPreview() {
    Column {
        SecondaryButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = MaterialTheme.dimens.distance16dp),
            text = "Secondary Button",
            expandIconContent = true,
            icon = R.drawable.codelabs_uikit_ic_search_grey,
            iconTint = MaterialTheme.colorScheme.primary.toArgb(),
            iconsGravity = IconsGravity.ICON_GRAVITY_TEXT_START,
            onClick = { },
        )

        SecondaryButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = MaterialTheme.dimens.distance16dp),
            text = "Secondary Button",
            expandIconContent = true,
            icon = R.drawable.codelabs_uikit_ic_search_grey,
            iconTint = MaterialTheme.colorScheme.primary.toArgb(),
            iconsGravity = IconsGravity.ICON_GRAVITY_TEXT_START,
            onClick = { },
            isLoading = true,
        )
    }
}

@Preview
@Composable
private fun SecondaryButtonMaxWidthIconExpandedTextEndPreview() {
    Column {
        SecondaryButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = MaterialTheme.dimens.distance16dp),
            text = "Secondary Button",
            expandIconContent = true,
            icon = R.drawable.codelabs_uikit_ic_search_grey,
            iconTint = MaterialTheme.colorScheme.primary.toArgb(),
            iconsGravity = IconsGravity.ICON_GRAVITY_TEXT_END,
            onClick = { },
        )

        SecondaryButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = MaterialTheme.dimens.distance16dp),
            text = "Secondary Button",
            expandIconContent = true,
            icon = R.drawable.codelabs_uikit_ic_search_grey,
            iconTint = MaterialTheme.colorScheme.primary.toArgb(),
            iconsGravity = IconsGravity.ICON_GRAVITY_TEXT_END,
            onClick = { },
            isLoading = true,
        )
    }
}
