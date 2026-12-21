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
private fun StaggeredGridSameHeightPreview() {
    StaggeredGrid(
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
private fun StaggeredGridDifferentHeightPreview() {
    StaggeredGrid(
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
 * A non-scrollable staggered (masonry-style) grid layout.
 *
 * This composable arranges its children into a fixed number of columns
 * and places each item into the column with the **current shortest height**,
 * producing a Pinterest-like staggered layout.
 *
 * Item placement is **height-balanced**, not row-first. As a result,
 * items may appear to “jump” between columns compared to their index
 * order. This behavior is intentional and expected for masonry layouts.
 *
 * All children are measured up front and the layout expands its height
 * based on content, making it safe to use inside another vertical
 * scrollable container (e.g. `Column` with `verticalScroll`).
 *
 * This layout is best suited for:
 * - Image-heavy or card-based content
 * - Discovery / inspiration UIs
 * - Content where strict reading order is NOT required
 *
 * For predictable row-first behavior, use `FixedGrid` instead.
 * For large or paginated datasets, prefer `LazyVerticalStaggeredGrid`.
 */
@Composable
fun StaggeredGrid(
    modifier: Modifier = Modifier,
    columns: Int = 2,
    horizontalSpacing: Dp,
    verticalSpacing: Dp,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        val columnWidths = IntArray(columns)
        val columnHeights = IntArray(columns)

        val spacingX = horizontalSpacing.roundToPx()
        val spacingY = verticalSpacing.roundToPx()

        val columnWidth = (constraints.maxWidth - spacingX * (columns - 1)) / columns
        columnWidths.fill(element = columnWidth)

        val placeableList = measurables.map { measurable ->
            measurable.measure(
                constraints.copy(
                    minWidth = columnWidth,
                    maxWidth = columnWidth
                )
            )
        }

        placeableList.forEach { placeable ->
            val shortestColumn = columnHeights
                .withIndex()
                .minBy { it.value }
                .index

            columnHeights[shortestColumn] += placeable.height + spacingY
        }

        val height = columnHeights.maxOrNull()
            ?.minus(spacingY)
            ?: constraints.minHeight

        if (measurables.isEmpty()) {
            layout(constraints.maxWidth, height = 0) {}
        } else {
            layout(constraints.maxWidth, height) {
                columnHeights.fill(0)

                placeableList.forEach { placeable ->
                    val column = columnHeights
                        .withIndex()
                        .minBy { it.value }
                        .index

                    val x = column * (columnWidth + spacingX)
                    val y = columnHeights[column]

                    placeable.placeRelative(x, y)
                    columnHeights[column] += placeable.height + spacingY
                }
            }
        }
    }
}
