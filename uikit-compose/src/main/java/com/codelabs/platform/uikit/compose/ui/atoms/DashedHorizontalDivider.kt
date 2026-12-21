package com.codelabs.platform.uikit.compose.ui.atoms

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.codelabs.platform.uikit.compose.theme.Grey400
import com.codelabs.platform.uikit.compose.theme.dimens

@Preview(showBackground = true, backgroundColor = 0xFFF5F5F5)
@Composable
private fun DashedHorizontalDividerPreview() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.dimens.distance24dp),
        verticalArrangement = Arrangement.Center
    ) {
        DashedHorizontalDivider()

        Spacer(modifier = Modifier.height(height = MaterialTheme.dimens.distance16dp))

        DashedHorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.dimens.distance16dp)
                .height(height = MaterialTheme.dimens.distance2dp),
            color = Grey400,
            thickness = MaterialTheme.dimens.distance2dp,
            dashWidth = MaterialTheme.dimens.distance8dp,
            dashGap = MaterialTheme.dimens.distance4dp
        )
    }
}


@Composable
fun DashedHorizontalDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.outlineVariant,
    thickness: Dp = MaterialTheme.dimens.distance1dp,
    dashWidth: Dp = MaterialTheme.dimens.distance6dp,
    dashGap: Dp = MaterialTheme.dimens.distance4dp
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height = thickness)
    ) {
        val dashWidthPx = dashWidth.toPx()
        val dashGapPx = dashGap.toPx()
        val strokeWidthPx = thickness.toPx()

        var startX = 0f
        val y = size.height / 2

        while (startX < size.width) {
            drawLine(
                color = color,
                start = Offset(startX, y),
                end = Offset(
                    x = (startX + dashWidthPx).coerceAtMost(size.width),
                    y = y
                ),
                strokeWidth = strokeWidthPx
            )
            startX += dashWidthPx + dashGapPx
        }
    }
}
