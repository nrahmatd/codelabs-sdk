package com.codelabs.platform.uikit.compose.ui.molecules.chipgroup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.codelabs.platform.uikit.compose.theme.Green100
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.compose.ui.atoms.InfoChip
import com.codelabs.platform.uikit.compose.uimodel.InfoChipUi

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun InfoChipGroupPreview() {
    InfoChipGroup(
        modifier = Modifier.padding(all = MaterialTheme.dimens.distance16dp),
        items = listOf(
            InfoChipUi(text = "Ahh-E500", containerColor = Green100, labelColor = MaterialTheme.colorScheme.onSurfaceVariant),
            InfoChipUi(text = "CSD-E02K", containerColor = Green100, labelColor = MaterialTheme.colorScheme.onSurfaceVariant),
            InfoChipUi(text = "SIP-E02K", containerColor = Green100, labelColor = MaterialTheme.colorScheme.onSurfaceVariant),
            InfoChipUi(text = "WFR-E01K", containerColor = Green100, labelColor = MaterialTheme.colorScheme.onSurfaceVariant),
            InfoChipUi(text = "PST-ED500", containerColor = MaterialTheme.colorScheme.primaryContainer, labelColor = MaterialTheme.colorScheme.onSurfaceVariant),
            InfoChipUi(text = "SIP-E01K", containerColor = MaterialTheme.colorScheme.primaryContainer, labelColor = MaterialTheme.colorScheme.onSurfaceVariant),
            InfoChipUi(text = "WFR-E500", containerColor = MaterialTheme.colorScheme.primaryContainer, labelColor = MaterialTheme.colorScheme.onSurfaceVariant),
            InfoChipUi(text = "SIP-E500", containerColor = MaterialTheme.colorScheme.surfaceVariant, labelColor = MaterialTheme.colorScheme.onSurfaceVariant),
            InfoChipUi(text = "TBK-E01K", containerColor = MaterialTheme.colorScheme.surfaceVariant, labelColor = MaterialTheme.colorScheme.onSurfaceVariant),
            InfoChipUi(text = "WFR-E02K", containerColor = MaterialTheme.colorScheme.surfaceVariant, labelColor = MaterialTheme.colorScheme.onSurfaceVariant),
            InfoChipUi(text = "WFR-E05K", containerColor = MaterialTheme.colorScheme.surfaceVariant, labelColor = MaterialTheme.colorScheme.onSurfaceVariant),
        )
    )
}

@Composable
fun InfoChipGroup(
    modifier: Modifier = Modifier,
    items: List<InfoChipUi>,
    horizontalSpacing: Dp = MaterialTheme.dimens.distance8dp,
    verticalSpacing: Dp = MaterialTheme.dimens.distance8dp
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(space = horizontalSpacing),
        verticalArrangement = Arrangement.spacedBy(space = verticalSpacing)
    ) {
        items.forEach { item ->
            InfoChip(
                containerColor = item.containerColor,
                label = item.text,
                labelColor = item.labelColor,
            )
        }
    }
}
