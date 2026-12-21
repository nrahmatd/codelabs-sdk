package com.codelabs.platform.uikit.compose.ui.molecules.chipgroup

import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape

/*
 * add the label in getLabel parameter using T data
 * default isEnabled is true but you can override this param using T data
 * modifier is for chip group modifier
 * contentModifier is modifier for each chip
 * isMultipleLine param return FlowRow if true, otherwise it return LazyRow
 * override the colors parameter to override or change the color of chips
 * see ChipGroupPreview class for the example
 */
@Composable
fun <T : Any> FilterChipGroup(
    modifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    initialSelectedIndex: Int = -1,
    items: List<T>,
    getLabel: (T) -> String,
    isMultiSelect: Boolean = true,
    isEnabled: ((T) -> Boolean)? = null,
    leftIcon: @Composable ((Boolean) -> Unit)? = {},
    rightIcon: @Composable ((Boolean) -> Unit)? = {},
    isMultipleLine: Boolean = true,
    colors: SelectableChipColors = FilterChipDefaults.filterChipColors(
        containerColor = MaterialTheme.colorScheme.surface,
        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        iconColor = MaterialTheme.colorScheme.outlineVariant,
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedTrailingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
    ),
    chipShape: Shape = FilterChipDefaults.shape,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    selectedBorderColor: Color = MaterialTheme.colorScheme.primary,
    onClick: (T) -> Unit,
) {
    if (isMultipleLine) {
        FlowRowChipGroup(
            modifier = modifier,
            contentModifier = contentModifier,
            initialSelectedIndex = initialSelectedIndex,
            items = items,
            getLabel = getLabel,
            isEnabled = isEnabled,
            leftIcon = { isSelected ->
                leftIcon?.let {
                    it(isSelected)
                }
            },
            rightIcon = { isSelected ->
                rightIcon?.let {
                    it(isSelected)
                }
            },
            isMultiSelect = isMultiSelect,
            colors = colors,
            borderColor = borderColor,
            selectedBorderColor = selectedBorderColor,
            chipShape = chipShape,
            onClick = onClick
        )
    } else {
        RowChipGroup(
            modifier = modifier,
            contentModifier = contentModifier,
            initialSelectedIndex = initialSelectedIndex,
            items = items,
            getLabel = getLabel,
            isEnabled = isEnabled,
            leftIcon = { isSelected ->
                leftIcon?.let {
                    it(isSelected)
                }
            },
            rightIcon = { isSelected ->
                rightIcon?.let {
                    it(isSelected)
                }
            },
            isMultiSelect = isMultiSelect,
            colors = colors,
            borderColor = borderColor,
            selectedBorderColor = selectedBorderColor,
            chipShape = chipShape,
            onClick = onClick
        )
    }
}
