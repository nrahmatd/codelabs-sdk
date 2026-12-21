package com.codelabs.platform.uikit.compose.ui.molecules.checkbox

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.compose.theme.UiKitTheme

@Composable
fun CheckBox(
    modifier: Modifier = Modifier,
    label: String? = null,
    description: String? = null,
    isEnabled: Boolean = true,
    isChecked: Boolean = false,
    colors: CheckboxColors = defaultCheckBoxColor(),
    onClick: ((Boolean) -> Unit)?,
) {
    CheckBoxRow(
        modifier = modifier.toggleable(
            value = isChecked,
            enabled = isEnabled && onClick != null,
            role = Role.Checkbox,
            onValueChange = { onClick?.invoke(it) },
        ),
        label = label,
        description = description,
        isEnabled = isEnabled,
    ) {
        Checkbox(checked = isChecked, onCheckedChange = null, enabled = isEnabled, colors = colors)
    }
}

/** Controlled tri-state row. Set the next state in [onStateChange]. */
@Composable
fun IndeterminateCheckBox(
    state: ToggleableState,
    onStateChange: ((ToggleableState) -> Unit)?,
    modifier: Modifier = Modifier,
    label: String? = null,
    description: String? = null,
    isEnabled: Boolean = true,
    colors: CheckboxColors = defaultCheckBoxColor(),
) {
    CheckBoxRow(
        modifier = modifier.triStateToggleable(
            state = state,
            enabled = isEnabled && onStateChange != null,
            role = Role.Checkbox,
            onClick = {
                onStateChange?.invoke(
                    when (state) {
                        ToggleableState.Off -> ToggleableState.On
                        ToggleableState.On -> ToggleableState.Indeterminate
                        ToggleableState.Indeterminate -> ToggleableState.Off
                    },
                )
            },
        ),
        label = label,
        description = description,
        isEnabled = isEnabled,
    ) {
        TriStateCheckbox(state = state, onClick = null, enabled = isEnabled, colors = colors)
    }
}

/** Compatibility overload for callers that pass a Boolean and use the built-in third state. */
@Composable
fun IndeterminateCheckBox(
    modifier: Modifier = Modifier,
    label: String? = null,
    description: String? = null,
    isEnabled: Boolean = true,
    isCheck: Boolean = false,
    colors: CheckboxColors = defaultCheckBoxColor(),
    onClick: ((ToggleableState) -> Unit)?,
) {
    var state by remember(isCheck) {
        mutableStateOf(if (isCheck) ToggleableState.On else ToggleableState.Off)
    }
    IndeterminateCheckBox(
        state = state,
        onStateChange = onClick?.let { callback ->
            { next ->
                state = next
                callback(next)
            }
        },
        modifier = modifier,
        label = label,
        description = description,
        isEnabled = isEnabled,
        colors = colors,
    )
}

@Composable
private fun CheckBoxRow(
    modifier: Modifier,
    label: String?,
    description: String?,
    isEnabled: Boolean,
    control: @Composable () -> Unit,
) {
    val spacing = UiKitTheme.spacing
    Row(
        modifier = modifier.sizeIn(minWidth = spacing.minimumTouchTarget, minHeight = spacing.minimumTouchTarget),
        horizontalArrangement = Arrangement.spacedBy(spacing.inlineGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        control()
        if (label != null || description != null) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.compactGap)) {
                label?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                description?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
internal fun defaultCheckBoxColor() = CheckboxDefaults.colors(
    checkedColor = MaterialTheme.colorScheme.primary,
    checkmarkColor = MaterialTheme.colorScheme.onPrimary,
    uncheckedColor = MaterialTheme.colorScheme.outline,
)

@Preview
@Composable
private fun CheckBoxPreview() {
    Column {
        CheckBox(
            isEnabled = true,
            isChecked = false,
            label = "random label",
            description = "random description"
        ) {
            println(it)
        }
        IndeterminateCheckBox(
            isEnabled = true,
            isCheck = false,
            label = "random label",
            description = "random description"
        ) {
            println(it)
        }
    }
}
