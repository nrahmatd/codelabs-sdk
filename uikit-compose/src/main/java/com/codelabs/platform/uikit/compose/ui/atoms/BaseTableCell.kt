package com.codelabs.platform.uikit.compose.ui.atoms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.compose.theme.dimens

@Composable
fun RowScope.BaseTableCell(
    weight: Float,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    border: BorderStroke? = BorderStroke(MaterialTheme.dimens.distance1dp, MaterialTheme.colorScheme.outlineVariant),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .weight(weight)
            .fillMaxHeight()
            .background(Color.Transparent, shape)
            .then(
                if (border != null) Modifier.border(border, shape) else Modifier
            )
            .padding(MaterialTheme.dimens.distance10dp),
        contentAlignment = Alignment.CenterStart,
        content = content
    )
}

@Preview
@Composable
private fun BaseTableCellPreview() {
    Row {
        BaseTableCell(weight = 1f) {
            Text(
                text = "BaseTableCell",
            )
        }
    }
}
