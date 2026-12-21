package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import com.codelabs.platform.uikit.compose.theme.UiKitTheme

@Composable
fun MetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    monospace: Boolean = false,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    val valueStyle: TextStyle = MaterialTheme.typography.headlineSmall
    OutlinedCard(modifier.semantics(mergeDescendants = true) {}) {
        Column(
            modifier = Modifier.padding(UiKitTheme.spacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(UiKitTheme.spacing.compactGap),
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                value,
                color = valueColor,
                style = valueStyle.copy(
                    fontFamily = if (monospace) FontFamily.Monospace else valueStyle.fontFamily,
                    fontFeatureSettings = "tnum",
                ),
            )
            supportingText?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
