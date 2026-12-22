package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Caller-controlled single choice between a few options. A check mark marks the selected option;
 * an optional [icon] is shown while the option is not selected.
 */
@Composable
fun <T : Any> SegmentedChoiceRow(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    icon: (@Composable (T) -> Unit)? = null,
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            val isSelected = option == selected
            SegmentedButton(
                selected = isSelected,
                onClick = { onSelect(option) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                icon = {
                    if (icon == null) {
                        SegmentedButtonDefaults.Icon(active = isSelected)
                    } else {
                        SegmentedButtonDefaults.Icon(active = isSelected) { icon(option) }
                    }
                },
                label = { Text(label(option)) },
            )
        }
    }
}
