package com.codelabs.platform.uikit.compose.ui.atoms.headercell

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.compose.theme.LightCreamCheese
import com.codelabs.platform.uikit.compose.theme.dimens

@Composable
fun RowScope.HeaderCell(text: String, shape: RoundedCornerShape, weight: Float) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
        modifier = Modifier
            .border(MaterialTheme.dimens.distance1dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(
                vertical = MaterialTheme.dimens.distance12dp,
                horizontal = MaterialTheme.dimens.distance16dp
            )
            .fillMaxHeight()
            .weight(weight)
    )
}

@Preview
@Composable
private fun HeaderCellPreview() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(MaterialTheme.dimens.distance56dp)
            .background(LightCreamCheese),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        HeaderCell(
            text = "Free Goods",
            shape = RoundedCornerShape(topStart = MaterialTheme.dimens.distance12dp),
            weight = 0.7f
        )
        HeaderCell(
            text = "Potential Free Goods",
            shape = RoundedCornerShape(topEnd = MaterialTheme.dimens.distance12dp),
            weight = 0.3f
        )
    }
}
