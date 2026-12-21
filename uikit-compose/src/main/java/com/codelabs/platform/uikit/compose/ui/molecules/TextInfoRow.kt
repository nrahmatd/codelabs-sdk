package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.compose.theme.dimens

@Composable
fun TextInfoRow(
    modifier: Modifier = Modifier,
    labelTextStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    valueTextStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    label: String,
    value: String,
    labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    valueColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = labelTextStyle,
            color = labelColor,
            modifier = Modifier
                .padding(vertical = MaterialTheme.dimens.distance9dp)
                .width(MaterialTheme.dimens.distance168dp)
        )

        Text(
            text = value,
            color = valueColor,
            style = valueTextStyle,
            modifier = Modifier.padding(vertical = MaterialTheme.dimens.distance8dp)
        )
    }
}

@Composable
fun TextInfoRow(
    modifier: Modifier = Modifier,
    labelTextStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    label: String,
    value: @Composable () -> Unit,
    labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = labelTextStyle,
            color = labelColor,
            modifier = Modifier
                .padding(vertical = MaterialTheme.dimens.distance9dp)
                .width(MaterialTheme.dimens.distance168dp)
        )
        value()
    }
}

@Preview
@Composable
private fun TextInfoRowPreview() {
    TextInfoRow(
        labelTextStyle = MaterialTheme.typography.titleSmall,
        valueTextStyle = MaterialTheme.typography.bodyMedium,
        label = "TextInfoRow",
        value = "TextInfoRow"
    )
}
