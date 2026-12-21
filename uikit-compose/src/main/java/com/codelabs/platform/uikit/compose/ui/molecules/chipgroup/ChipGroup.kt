@file:OptIn(ExperimentalLayoutApi::class)

package com.codelabs.platform.uikit.compose.ui.molecules.chipgroup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.compose.ui.atoms.CountBadge

@Composable
internal fun <T : Any> RowChipGroup(
    modifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    initialSelectedIndex: Int = -1,
    items: List<T>,
    getLabel: (T) -> String,
    getBadge: ((T) -> String?)? = null,
    isEnabled: ((T) -> Boolean)? = null,
    isMultiSelect: Boolean,
    leftIcon: @Composable (Boolean) -> Unit?,
    rightIcon: @Composable (Boolean) -> Unit?,
    colors: SelectableChipColors,
    borderColor: Color,
    selectedBorderColor: Color,
    chipShape: Shape = FilterChipDefaults.shape,
    badgeSize: Dp = MaterialTheme.dimens.distance24dp,
    badgeBackgroundColor: Color = MaterialTheme.colorScheme.primary,
    badgeTextColor: Color = MaterialTheme.colorScheme.onPrimary,
    selectable: Boolean = true,
    onClick: (T) -> Unit,
) {
    val selectedItems: MutableMap<T, Boolean> = mutableMapOf()
    val selectedIndex = remember { mutableIntStateOf(value = initialSelectedIndex) }

    LazyRow(
        modifier = modifier.fillMaxWidth()
    ) {
        itemsIndexed(items) { index, item ->
            val enabled = isEnabled?.let { it(item) } ?: true
            val isSelected: Boolean = if (isMultiSelect) {
                selectedItems[item] ?: false
            } else {
                index == selectedIndex.intValue
            }

            FilterChip(
                modifier = contentModifier.padding(MaterialTheme.dimens.distance0dp),
                selected = if (selectable) {
                    isSelected
                } else {
                    false
                },
                onClick = {
                    if (isMultiSelect) {
                        selectedItems[item] = !isSelected
                    } else {
                        selectedIndex.intValue = index
                    }
                    onClick(item)
                },
                label = { Text(getLabel(item)) },
                enabled = enabled,
                leadingIcon = {
                    leftIcon(isSelected)
                },
                trailingIcon = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(
                            space = MaterialTheme.dimens.distance2dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rightIcon(isSelected)

                        getBadge?.invoke(item)?.let { badgeText ->
                            CountBadge(
                                count = badgeText,
                                size = badgeSize,
                                backgroundColor = if (enabled) badgeBackgroundColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                contentColor = badgeTextColor
                            )
                        }
                    }
                },
                shape = chipShape,
                colors = colors,
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = borderColor,
                    selectedBorderColor = selectedBorderColor,
                ),
            )
        }
    }
}

@Composable
internal fun <T : Any> FlowRowChipGroup(
    modifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    initialSelectedIndex: Int = -1,
    items: List<T>,
    getLabel: (T) -> String,
    getBadge: ((T) -> String?)? = null,
    isEnabled: ((T) -> Boolean)? = null,
    isMultiSelect: Boolean,
    leftIcon: @Composable (Boolean) -> Unit?,
    rightIcon: @Composable (Boolean) -> Unit?,
    colors: SelectableChipColors,
    borderColor: Color,
    selectedBorderColor: Color,
    chipShape: Shape = FilterChipDefaults.shape,
    badgeSize: Dp = MaterialTheme.dimens.distance24dp,
    badgeBackgroundColor: Color = MaterialTheme.colorScheme.primary,
    badgeTextColor: Color = MaterialTheme.colorScheme.onPrimary,
    selectable: Boolean = true,
    onClick: (T) -> Unit,
) {
    val selectedItems: SnapshotStateMap<T, Boolean> = SnapshotStateMap()
    val selectedIndex = remember { mutableIntStateOf(value = initialSelectedIndex) }

    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(MaterialTheme.dimens.distance2dp),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.distance0dp),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.distance0dp),
    ) {
        items.forEachIndexed { index, item ->
            val enabled = isEnabled?.let { it(item) } ?: true

            if (item !in selectedItems) {
                selectedItems[item] = false
            }
            val isSelected: Boolean = if (isMultiSelect) {
                selectedItems[item] ?: false
            } else {
                index == selectedIndex.intValue
            }

            FilterChip(
                modifier = contentModifier.padding(MaterialTheme.dimens.distance0dp),
                selected = if (selectable) {
                    isSelected
                } else {
                    false
                },
                onClick = {
                    if (isMultiSelect) {
                        selectedItems[item] = !isSelected
                    } else {
                        selectedIndex.intValue = index
                    }
                    onClick(item)
                },
                label = { Text(getLabel(item)) },
                enabled = enabled,
                leadingIcon = {
                    leftIcon(isSelected)
                },
                trailingIcon = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(
                            space = MaterialTheme.dimens.distance2dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rightIcon(isSelected)

                        getBadge?.invoke(item)?.let { badgeText ->
                            CountBadge(
                                count = badgeText,
                                size = badgeSize,
                                backgroundColor = if (enabled) badgeBackgroundColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                contentColor = badgeTextColor
                            )
                        }
                    }
                },
                shape = chipShape,
                colors = colors,
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = borderColor,
                    selectedBorderColor = selectedBorderColor,
                ),
            )
        }
    }
}
