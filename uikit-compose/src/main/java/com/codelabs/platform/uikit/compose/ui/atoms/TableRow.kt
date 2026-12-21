package com.codelabs.platform.uikit.compose.ui.atoms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.codelabs.platform.uikit.compose.ui.molecules.TextTableCell

@Composable
fun TableRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        content = content
    )
}

@Composable
private fun TableRowPreview() {
    TableRow {
        TextTableCell(
            modifier = Modifier.background(MaterialTheme.colorScheme.outlineVariant),
            text = "TableRow",
            weight = 1f,
            textStyle = MaterialTheme.typography.bodyLarge
        )
    }
}
