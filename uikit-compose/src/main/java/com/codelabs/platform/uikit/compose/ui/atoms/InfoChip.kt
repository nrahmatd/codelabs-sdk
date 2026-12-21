package com.codelabs.platform.uikit.compose.ui.atoms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.codelabs.platform.uikit.compose.theme.Green100
import com.codelabs.platform.uikit.compose.theme.Green700
import com.codelabs.platform.uikit.compose.theme.dimens

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun InfoChipPreview() {
    FlowRow(
        modifier = Modifier.padding(all = MaterialTheme.dimens.distance16dp),
        horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.dimens.distance8dp),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.dimens.distance8dp)
    ) {
        InfoChip(
            label = "Ahh-E500",
            containerColor = Green100
        )
        InfoChip(
            label = "CSD-E02K",
            containerColor = Green100
        )
        InfoChip(
            label = "SIP-E01K",
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
        InfoChip(
            label = "WFR-E500",
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
        InfoChip(
            label = "TBK-E01K",
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            labelColor = Green700
        )
    }
}

@Composable
fun InfoChip(
    modifier: Modifier = Modifier,
    containerColor: Color,
    label: String,
    labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    labelStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    cornerRadius: Dp = MaterialTheme.dimens.distance8dp
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(size = cornerRadius),
        color = containerColor
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(
                horizontal = MaterialTheme.dimens.distance12dp,
                vertical = MaterialTheme.dimens.distance6dp
            ),
            style = labelStyle,
            color = labelColor
        )
    }
}
