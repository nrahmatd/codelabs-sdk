package com.codelabs.platform.uikit.compose.ui.atoms

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codelabs.platform.uikit.compose.theme.dimens

@Composable
fun SemiCircleProgress(
    percentage: Float,
    modifier: Modifier = Modifier,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    textStyle: TextStyle = MaterialTheme.typography.headlineMedium,
) {
    val progress = if (percentage.isFinite()) percentage.coerceIn(0f, 1f) else 0f

    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(2f)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(progress, 0f..1f) }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f)
        ) {
            val strokeWidth = 12.dp.toPx()
            val diameter = (size.width - 2 * strokeWidth).coerceAtLeast(0f)
            if (diameter == 0f) return@Canvas
            val arcSize = Size(diameter, diameter)
            val origin = Offset((size.width - diameter) / 2, strokeWidth / 2)
            val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)

            drawArc(
                color = inactiveColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = origin,
                size = arcSize,
                style = stroke,
            )

            if (progress > 0f) {
                drawArc(
                    color = activeColor,
                    startAngle = 180f,
                    sweepAngle = 180f * progress,
                    useCenter = false,
                    topLeft = origin,
                    size = arcSize,
                    style = stroke,
                )
            }
        }

        Text(
            text = "${(progress * 100).toInt()}%",
            style = textStyle,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun SemiCircleProgressPreview() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = "SemiCircleProgress Title")
            Text(text = "SemiCircleProgress Subtitle")
        }
        SemiCircleProgress(
            modifier = Modifier
                .width(MaterialTheme.dimens.distance200dp)
                .padding(MaterialTheme.dimens.distance16dp),
            textStyle = MaterialTheme.typography.titleLarge,
            percentage = 0.3f
        )
    }
}
