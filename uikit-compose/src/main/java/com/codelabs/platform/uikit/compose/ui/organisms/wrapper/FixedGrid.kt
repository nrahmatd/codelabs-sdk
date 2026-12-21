package com.codelabs.platform.uikit.compose.ui.organisms.wrapper

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.codelabs.platform.uikit.compose.theme.dimens

@Composable
private fun SampleCard(
    text: String,
    height: Dp
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(
                color = Color.LightGray,
                shape = RoundedCornerShape(size = MaterialTheme.dimens.distance8dp)
            )
            .padding(all = MaterialTheme.dimens.distance8dp)
    ) {
        Text(text = text)
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun FixedGridSameHeightPreview() {
    FixedGrid(
        modifier = Modifier.padding(all = MaterialTheme.dimens.distance16dp),
        columns = 2,
        horizontalSpacing = MaterialTheme.dimens.distance8dp,
        verticalSpacing = MaterialTheme.dimens.distance8dp
    ) {
        SampleCard(text = "Item 1", height = MaterialTheme.dimens.distance80dp)
        SampleCard(text = "Item 2", height = MaterialTheme.dimens.distance80dp)
        SampleCard(text = "Item 3", height = MaterialTheme.dimens.distance80dp)
        SampleCard(text = "Item 4", height = MaterialTheme.dimens.distance80dp)
        SampleCard(text = "Item 5", height = MaterialTheme.dimens.distance80dp)
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun FixedGridDifferentHeightPreview() {
    FixedGrid(
        modifier = Modifier.padding(all = MaterialTheme.dimens.distance16dp),
        columns = 2,
        horizontalSpacing = MaterialTheme.dimens.distance8dp,
        verticalSpacing = MaterialTheme.dimens.distance8dp
    ) {
        SampleCard(text = "Item 1", height = MaterialTheme.dimens.distance140dp)
        SampleCard(text = "Item 2", height = MaterialTheme.dimens.distance80dp)
        SampleCard(text = "Item 3", height = MaterialTheme.dimens.distance120dp)
        SampleCard(text = "Item 4", height = MaterialTheme.dimens.distance60dp)
        SampleCard(text = "Item 5", height = MaterialTheme.dimens.distance100dp)
    }
}

/**
 * A non-scrollable fixed grid layout.
 *
 * This composable arranges its children into a fixed number of columns
 * and places items in a **row-first (left-to-right, top-to-bottom)** order,
 * similar to a traditional `RecyclerView` with `GridLayoutManager`.
 *
 * Unlike a staggered / masonry grid, this layout does NOT attempt to
 * balance column heights. Each row’s height is determined by the tallest
 * item in that row, ensuring predictable visual order and scan-friendly UI.
 *
 * All children are measured up front and the layout expands its height
 * based on content, making it safe to use inside another vertical
 * scrollable container (e.g. `Column` with `verticalScroll`).
 *
 * This layout is best suited for:
 * - Product / SKU grids
 * - Data-heavy UIs where reading order matters
 * - Embedded grids that must wrap content height
 *
 * For large or paginated datasets, prefer `LazyVerticalGrid` instead.
 */
@Composable
fun FixedGrid(
    modifier: Modifier = Modifier,
    columns: Int = 2,
    horizontalSpacing: Dp,
    verticalSpacing: Dp,
    content: @Composable () -> Unit
) {
    require(columns > 0) { "The number of grid columns must be positive" }
    Layout(
        content = content,
        modifier = modifier,
    ) { measurables, constraints ->
        if (measurables.isEmpty()) {
            val width = if (constraints.hasBoundedWidth) constraints.maxWidth else constraints.minWidth
            return@Layout layout(width, constraints.minHeight) {}
        }

        val spacingX = horizontalSpacing.roundToPx().coerceAtLeast(0)
        val spacingY = verticalSpacing.roundToPx().coerceAtLeast(0)
        val gridWidth = if (constraints.hasBoundedWidth) {
            constraints.maxWidth
        } else {
            val cellWidth = measurables.maxOf { it.maxIntrinsicWidth(constraints.maxHeight) }
            maxOf(constraints.minWidth, cellWidth * columns + spacingX * (columns - 1))
        }
        val columnWidth = ((gridWidth - spacingX * (columns - 1)) / columns).coerceAtLeast(0)

        val placeableList = measurables.map {
            it.measure(
                constraints.copy(
                    minWidth = columnWidth,
                    maxWidth = columnWidth,
                    minHeight = 0,
                ),
            )
        }

        val rowHeights = IntArray((placeableList.size - 1) / columns + 1)
        placeableList.forEachIndexed { index, placeable ->
            val row = index / columns
            rowHeights[row] = maxOf(rowHeights[row], placeable.height)
        }

        val height = rowHeights.sum() + spacingY * rowHeights.lastIndex
        layout(gridWidth, height.coerceIn(constraints.minHeight, constraints.maxHeight)) {
            var y = 0
            placeableList.forEachIndexed { index, placeable ->
                val column = index % columns
                val x = column * (columnWidth + spacingX)
                placeable.placeRelative(x, y)

                if (column == columns - 1) {
                    y += rowHeights[index / columns] + spacingY
                }
            }
        }
    }
}
