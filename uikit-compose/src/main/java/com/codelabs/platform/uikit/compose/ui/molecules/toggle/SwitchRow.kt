package com.codelabs.platform.uikit.compose.ui.molecules.toggle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.compose.theme.CodelabsUiKitTheme
import com.codelabs.platform.uikit.compose.theme.UiKitTheme

/**
 * Controlled labeled switch row where the entire row acts as one [Role.Switch] target.
 *
 * [contentPadding] is applied inside the toggle target, so padded areas stay clickable. It defaults
 * to a vertical [UiKitTheme.spacing] inline gap.
 */
@Composable
fun SwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true,
    contentPadding: PaddingValues? = null,
    colors: SwitchColors = defaultSwitchColors(),
) {
    val spacing = UiKitTheme.spacing
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .sizeIn(
                minWidth = spacing.minimumTouchTarget,
                minHeight = spacing.minimumTouchTarget,
            )
            .padding(contentPadding ?: PaddingValues(vertical = spacing.inlineGap)),
        horizontalArrangement = Arrangement.spacedBy(spacing.itemGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(spacing.compactGap),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            description?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            colors = colors,
        )
    }
}

@Composable
internal fun defaultSwitchColors(): SwitchColors = SwitchDefaults.colors(
    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
    checkedTrackColor = MaterialTheme.colorScheme.primary,
    checkedBorderColor = MaterialTheme.colorScheme.primary,
    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    uncheckedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
)

@Preview(name = "SwitchRow Light", showBackground = true)
@Composable
private fun SwitchRowLightPreview() {
    CodelabsUiKitTheme(darkTheme = false) {
        SwitchRowPreviewContent()
    }
}

@Preview(name = "SwitchRow Dark", showBackground = true)
@Composable
private fun SwitchRowDarkPreview() {
    CodelabsUiKitTheme(darkTheme = true) {
        SwitchRowPreviewContent()
    }
}

@Composable
private fun SwitchRowPreviewContent() {
    val spacing = UiKitTheme.spacing
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.padding(spacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(spacing.inlineGap),
        ) {
            SwitchRow(
                label = "Notifications",
                description = "Receive alerts when status changes",
                checked = true,
                onCheckedChange = {},
            )
            SwitchRow(
                label = "Compact layout",
                checked = false,
                onCheckedChange = {},
            )
            SwitchRow(
                label = "Offline sync",
                description = "Unavailable while signed out",
                checked = false,
                enabled = false,
                onCheckedChange = {},
            )
        }
    }
}
