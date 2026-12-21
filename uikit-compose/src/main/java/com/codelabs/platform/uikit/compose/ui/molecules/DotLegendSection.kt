package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.compose.theme.Green200
import com.codelabs.platform.uikit.compose.theme.LightBlue100
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.compose.uimodel.DotLegendUi

@Preview(showBackground = true)
@Composable
private fun DotLegendSectionPreview() {
    DotLegendSection(
        title = "Eceran Belum Dibeli",
        items = listOf(
            DotLegendUi(
                color = Green200,
                label = "3 Poin"
            ),
            DotLegendUi(
                color = LightBlue100,
                label = "2 Poin"
            ),
            DotLegendUi(
                color = MaterialTheme.colorScheme.outlineVariant,
                label = "1 Poin"
            )
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun DotLegendSectionPreview_10Items() {
    DotLegendSection(
        title = "Eceran Belum Dibeli",
        items = listOf(
            DotLegendUi(color = Green200, label = "10 Poin"),
            DotLegendUi(color = Green200, label = "9 Poin"),
            DotLegendUi(color = Green200, label = "8 Poin"),
            DotLegendUi(color = LightBlue100, label = "7 Poin"),
            DotLegendUi(color = LightBlue100, label = "6 Poin"),
            DotLegendUi(color = LightBlue100, label = "5 Poin"),
            DotLegendUi(color = MaterialTheme.colorScheme.outlineVariant, label = "4 Poin"),
            DotLegendUi(color = MaterialTheme.colorScheme.outlineVariant, label = "3 Poin"),
            DotLegendUi(color = MaterialTheme.colorScheme.outlineVariant, label = "2 Poin"),
            DotLegendUi(color = MaterialTheme.colorScheme.outlineVariant, label = "1 Poin")
        )
    )
}

@Composable
fun DotLegendSection(
    modifier: Modifier = Modifier,
    title: String,
    items: List<DotLegendUi>
) {
    Column(modifier = modifier) {

        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(MaterialTheme.dimens.distance12dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.dimens.distance24dp),
            verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.dimens.distance8dp)
        ) {
            items.forEach { item ->
                DotLegendItem(
                    color = item.color,
                    label = item.label
                )
            }
        }
    }
}
