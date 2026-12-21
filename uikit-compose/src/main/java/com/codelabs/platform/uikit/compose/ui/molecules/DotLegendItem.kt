package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.compose.theme.Green200
import com.codelabs.platform.uikit.compose.theme.LightBlue100
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.compose.ui.atoms.DotIndicator

@Preview(showBackground = true)
@Composable
private fun DotLegendItemPreview() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.dimens.distance16dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DotLegendItem(
            color = Green200,
            label = "3 Poin"
        )
        DotLegendItem(
            color = LightBlue100,
            label = "2 Poin"
        )
        DotLegendItem(
            color = MaterialTheme.colorScheme.outlineVariant,
            label = "1 Poin"
        )
    }
}

@Composable
fun DotLegendItem(
    modifier: Modifier = Modifier,
    color: Color,
    label: String
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        DotIndicator(
            modifier = Modifier.size(size = MaterialTheme.dimens.distance10dp),
            color = color
        )

        Spacer(modifier = Modifier.width(width = MaterialTheme.dimens.distance8dp))

        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
