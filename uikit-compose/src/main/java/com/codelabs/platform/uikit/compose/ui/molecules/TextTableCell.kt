package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.compose.ui.atoms.BaseTableCell

@Composable
fun RowScope.TextTableCell(
    text: String,
    weight: Float,
    modifier: Modifier = Modifier,
    isHeader: Boolean = false,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    textAlign: TextAlign = TextAlign.Start,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium
) {
    val fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal

    BaseTableCell(weight = weight, modifier = modifier) {
        Text(
            text = text,
            fontWeight = fontWeight,
            style = textStyle,
            color = textColor,
            textAlign = textAlign,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview
@Composable
private fun TextTableCell() {
    Row {
        TextTableCell(
            modifier = Modifier.background(MaterialTheme.colorScheme.outlineVariant),
            text = "TextTableCell",
            weight = 1f,
            textStyle = MaterialTheme.typography.bodyLarge
        )
    }
}
