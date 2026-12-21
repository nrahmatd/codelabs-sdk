package com.codelabs.platform.uikit.compose.ui.molecules.chipgroup

import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableChipColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.codelabs.platform.uikit.compose.theme.dimens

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
fun <T : Any> ChoiceChipGroup(
    modifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    initialSelectedIndex: Int = -1,
    items: List<T>,
    getLabel: (T) -> String,
    getBadge: ((T) -> String?)? = null,
    isEnabled: ((T) -> Boolean)? = null,
    leftIcon: @Composable ((isSelected: Boolean) -> Unit)? = {},
    rightIcon: @Composable ((isSelected: Boolean) -> Unit)? = {},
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
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    selectedBorderColor: Color = MaterialTheme.colorScheme.primary,
    chipShape: Shape = FilterChipDefaults.shape,
    badgeSize: Dp = MaterialTheme.dimens.distance24dp,
    badgeBackgroundColor: Color = MaterialTheme.colorScheme.primary,
    badgeTextColor: Color = MaterialTheme.colorScheme.onPrimary,
    onClick: (T) -> Unit,
) {
    if (isMultipleLine) {
        FlowRowChipGroup(
            modifier = modifier,
            contentModifier = contentModifier,
            initialSelectedIndex = initialSelectedIndex,
            items = items,
            getLabel = getLabel,
            getBadge = getBadge,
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
            isMultiSelect = false,
            colors = colors,
            borderColor = borderColor,
            selectedBorderColor = selectedBorderColor,
            chipShape = chipShape,
            badgeBackgroundColor = badgeBackgroundColor,
            badgeTextColor = badgeTextColor,
            onClick = onClick
        )
    } else {
        RowChipGroup(
            modifier = modifier,
            contentModifier = contentModifier,
            initialSelectedIndex = initialSelectedIndex,
            items = items,
            getLabel = getLabel,
            getBadge = getBadge,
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
            isMultiSelect = false,
            colors = colors,
            borderColor = borderColor,
            selectedBorderColor = selectedBorderColor,
            chipShape = chipShape,
            badgeSize = badgeSize,
            badgeBackgroundColor = badgeBackgroundColor,
            badgeTextColor = badgeTextColor,
            onClick = onClick
        )
    }
}
