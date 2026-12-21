package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.codelabs.platform.uikit.compose.theme.UiKitStatus
import com.codelabs.platform.uikit.compose.theme.UiKitTheme
import com.codelabs.platform.uikit.compose.theme.colors

@Composable
fun ActionTile(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    status: UiKitStatus = UiKitStatus.Info,
    icon: @Composable (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    val colors = status.colors
    OutlinedCard(modifier.heightIn(min = UiKitTheme.spacing.minimumTouchTarget), onClick = onClick) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(UiKitTheme.spacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(UiKitTheme.spacing.inlineGap),
        ) {
            if (icon != null || trailing != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(UiKitTheme.spacing.inlineGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    icon?.let {
                        Surface(shape = MaterialTheme.shapes.medium, color = colors.container, contentColor = colors.content) {
                            Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) { it() }
                        }
                    }
                    trailing?.let {
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) { it() }
                    }
                }
            }
            Text(title, style = MaterialTheme.typography.titleSmall)
            subtitle?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
