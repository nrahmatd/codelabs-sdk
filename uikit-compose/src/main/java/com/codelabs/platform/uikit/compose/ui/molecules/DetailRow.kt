package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.codelabs.platform.uikit.compose.theme.UiKitTheme

@Composable
fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    monospace: Boolean = false,
    selectable: Boolean = false,
    trailing: @Composable (() -> Unit)? = null,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(UiKitTheme.spacing.itemGap),
        verticalArrangement = Arrangement.spacedBy(UiKitTheme.spacing.compactGap),
    ) {
        Text(
            label,
            modifier = Modifier.widthIn(min = 88.dp).weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        val valueText: @Composable () -> Unit = {
            val style = MaterialTheme.typography.bodyMedium
            Text(value, style = if (monospace) style.copy(fontFamily = FontFamily.Monospace) else style)
        }
        if (selectable) {
            SelectionContainer(content = valueText)
        } else {
            valueText()
        }
        trailing?.invoke()
    }
}
