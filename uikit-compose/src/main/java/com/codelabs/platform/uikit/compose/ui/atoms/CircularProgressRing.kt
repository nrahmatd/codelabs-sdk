package com.codelabs.platform.uikit.compose.ui.atoms

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Draws determinate progress in a circle. A null value shows the track and optional content. */
@Composable
fun CircularProgressRing(
    progress: Float?,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.outlineVariant,
    strokeWidth: Dp = 6.dp,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val fraction = progress?.takeIf(Float::isFinite)?.coerceIn(0f, 1f)
    Box(
        modifier = modifier.size(80.dp).semantics {
            fraction?.let { progressBarRangeInfo = ProgressBarRangeInfo(it, 0f..1f) }
        },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.matchParentSize()) {
            val width = strokeWidth.toPx().coerceIn(0f, size.minDimension / 2)
            if (width == 0f) return@Canvas
            val diameter = size.minDimension - width
            val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
            val stroke = Stroke(width = width, cap = StrokeCap.Round)
            drawCircle(trackColor, radius = diameter / 2, style = stroke)
            if (fraction != null && fraction > 0f) {
                drawArc(color, -90f, fraction * 360f, false, topLeft, Size(diameter, diameter), style = stroke)
            }
        }
        content()
    }
}
