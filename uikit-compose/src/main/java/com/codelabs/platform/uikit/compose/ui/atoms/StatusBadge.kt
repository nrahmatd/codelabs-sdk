package com.codelabs.platform.uikit.compose.ui.atoms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.codelabs.platform.uikit.compose.theme.UiKitContentColors
import com.codelabs.platform.uikit.compose.theme.UiKitStatus
import com.codelabs.platform.uikit.compose.theme.UiKitTheme
import com.codelabs.platform.uikit.compose.theme.colors

@Composable
fun StatusBadge(
    label: String,
    modifier: Modifier = Modifier,
    status: UiKitStatus = UiKitStatus.Neutral,
    showDot: Boolean = false,
    colors: UiKitContentColors = status.colors,
) {
    Surface(modifier, shape = CircleShape, color = colors.container, contentColor = colors.content) {
        Row(
            modifier = Modifier.padding(horizontal = UiKitTheme.spacing.inlineGap, vertical = UiKitTheme.spacing.compactGap),
            horizontalArrangement = Arrangement.spacedBy(UiKitTheme.spacing.compactGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showDot) {
                Box(Modifier.size(6.dp).background(colors.content, CircleShape))
            }
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}
