package com.codelabs.platform.uikit.compose.ui.organisms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.codelabs.platform.uikit.R
import com.codelabs.platform.uikit.compose.theme.UiKitTheme
import com.codelabs.platform.uikit.compose.theme.dimens
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop

@Preview(showBackground = true)
@Composable
private fun SearchBarPreview() {
    MaterialTheme {
        SearchBar(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = MaterialTheme.dimens.distance16dp),
            placeHolder = "Search products..."
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchBarCompactPreview() {
    MaterialTheme {
        SearchBar(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = MaterialTheme.dimens.distance16dp),
            placeHolder = "Compact search",
            height = MaterialTheme.dimens.distance40dp,
            cornerRadius = MaterialTheme.dimens.distance12dp
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchBarWithTrailingPreview() {
    MaterialTheme {
        SearchBar(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = MaterialTheme.dimens.distance16dp),
            defaultTextValue = "Hello",
            placeHolder = "Search...",
        )
    }
}

/**
 * Reusable SearchBar component with built-in debounce support.
 *
 * Features:
 * - Debounced text change callback via [debounceTimeout]
 * - Fully customizable height, corner radius, border, and background
 * - Optional leading search icon
 * - Optional trailing composable slot (e.g., clear button)
 * - Click callback for non-editable / trigger-only use cases
 *
 * Parameters:
 * @param height Controls the overall height of the SearchBar.
 * @param cornerRadius Controls the rounded shape of the container.
 * @param backgroundColor Sets the background color of the SearchBar.
 * @param borderColor Sets the border color.
 * @param borderWidth Sets the border thickness.
 * @param showSearchIcon Determines whether the leading search icon is visible.
 * @param debounceTimeout Delay before triggering [onValueChange].
 * @param onSearchBarClick Invoked when the SearchBar container is clicked.
 * @param onValueChange Invoked after debounce when the text changes.
 *
 * Notes:
 * - Initial value does not trigger [onValueChange] due to drop(1).
 * - Designed to follow MaterialTheme.dimens for consistent spacing.
 */
@OptIn(FlowPreview::class)
@Composable
fun SearchBar(
    modifier: Modifier = Modifier,
    defaultTextValue: String = "",
    singleLine: Boolean = true,
    placeHolder: String = "",
    debounceTimeout: Long = 500L,
    height: Dp = UiKitTheme.spacing.minimumTouchTarget,
    cornerRadius: Dp = MaterialTheme.dimens.distance100dp,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    borderWidth: Dp = MaterialTheme.dimens.distance1dp,
    showSearchIcon: Boolean = true,
    showClearIcon: Boolean = true,
    onSearchBarClick: (() -> Unit)? = null,
    onValueChange: (String) -> Unit = {}
) {
    val interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
    val focusRequester: FocusRequester = remember { FocusRequester() }

    var text by rememberSaveable(defaultTextValue) { mutableStateOf(defaultTextValue) }
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    LaunchedEffect(defaultTextValue, debounceTimeout) {
        snapshotFlow { text }
            .drop(count = 1)
            .debounce(timeoutMillis = debounceTimeout.coerceAtLeast(0))
            .collect { currentOnValueChange(it) }
    }

    Row(
        modifier = modifier
            .height(height = height)
            .clip(shape = RoundedCornerShape(size = cornerRadius))
            .background(color = backgroundColor)
            .border(
                border = BorderStroke(width = borderWidth, color = borderColor),
                shape = RoundedCornerShape(size = cornerRadius)
            )
            .clickable(
                enabled = onSearchBarClick != null,
                onClick = { onSearchBarClick?.invoke() }
            )
            .padding(horizontal = MaterialTheme.dimens.distance12dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        if (showSearchIcon) {
            Icon(
                painter = painterResource(id = R.drawable.codelabs_uikit_uikit_ic_magnifier_search),
                contentDescription = stringResource(R.string.codelabs_uikit_text_desc_open_search),
                modifier = Modifier
                    .size(size = MaterialTheme.dimens.distance20dp)
                    .clickable(onClick = { focusRequester.requestFocus() }),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(
                modifier = Modifier.width(width = MaterialTheme.dimens.distance8dp)
            )
        }

        BasicTextField(
            modifier = Modifier
                .weight(weight = 1f)
                .focusRequester(focusRequester = focusRequester),
            interactionSource = interactionSource,
            value = text,
            onValueChange = { value: String ->
                text = value
            },
            singleLine = singleLine,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface,
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { innerTextField: @Composable () -> Unit ->
                if (text.isEmpty()) {
                    Text(
                        text = placeHolder,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                innerTextField()
            }
        )

        if (showClearIcon && text.isNotEmpty()) {
            Spacer(
                modifier = Modifier.width(width = MaterialTheme.dimens.distance8dp)
            )

            Box(
                modifier = Modifier
                    .size(size = MaterialTheme.dimens.distance24dp)
                    .clip(shape = RoundedCornerShape(size = MaterialTheme.dimens.distance12dp))
                    .background(color = MaterialTheme.colorScheme.secondaryContainer)
                    .clickable {
                        text = ""
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.codelabs_uikit_ic_close),
                    contentDescription = stringResource(R.string.codelabs_uikit_clear_search),
                    modifier = Modifier.size(size = MaterialTheme.dimens.distance16dp),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}
