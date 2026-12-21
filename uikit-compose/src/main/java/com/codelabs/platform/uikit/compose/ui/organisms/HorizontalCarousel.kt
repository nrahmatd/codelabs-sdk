package com.codelabs.platform.uikit.compose.ui.organisms

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.CarouselItemScope
import androidx.compose.material3.carousel.HorizontalUncontainedCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.codelabs.platform.uikit.compose.theme.dimens

/**
 * A reusable horizontal carousel component that displays a scrollable list of items.
 *
 * This component wraps the [HorizontalUncontainedCarousel] and provides a generic item rendering
 * mechanism using a composable lambda with access to the [CarouselItemScope].
 *
 * @param items The list of items to be displayed in the carousel.
 * @param modifier Optional [Modifier] to apply to the carousel container.
 * @param itemWidth The width of each item in the carousel.
 * @param itemSpacing The horizontal spacing between items.
 * @param onItemClick Callback invoked when an item is clicked.
 * @param itemContent A composable lambda that defines the UI of each carousel item.
 *
 * Usage:
 * ```
 * HorizontalCarouselComponent(
 *     items = listOf("Item 1", "Item 2", "Item 3"),
 *     itemWidth = 200.dp,
 *     itemSpacing = 8.dp
 * ) { item ->
 *     Text(text = item, modifier = Modifier.fillMaxWidth())
 * }
 * ```
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> HorizontalCarousel(
    items: List<T>,
    modifier: Modifier = Modifier,
    itemWidth: Dp,
    itemSpacing: Dp,
    onItemClick: (T) -> Unit = {},
    itemContent: @Composable CarouselItemScope.(T) -> Unit
) {
    HorizontalUncontainedCarousel(
        state = rememberCarouselState { items.size },
        itemWidth = itemWidth,
        itemSpacing = itemSpacing,
        modifier = modifier
    ) { itemIndex ->
        val item = items[itemIndex]
        Box(
            modifier = Modifier.clickable { onItemClick(item) }
        ) {
            itemContent(item)
        }
    }
}

@Preview(showBackground = true)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HorizontalCarouselComponentPreview() {
    val dummyItems = listOf("Satu", "Dua", "Tiga", "Empat")
    val widthPx = LocalWindowInfo.current.containerSize.width
    val screenWidth = with(LocalDensity.current) { widthPx.toDp() }

    HorizontalCarousel(
        items = dummyItems,
        itemWidth = screenWidth,
        itemSpacing = MaterialTheme.dimens.distance8dp,
        onItemClick = { clickedItem ->
            println("Clicked: $clickedItem")
        }
    ) { item ->
        Card(
            modifier = Modifier
                .height(MaterialTheme.dimens.distance120dp)
                .fillMaxWidth()
                .maskClip(shape = RoundedCornerShape(MaterialTheme.dimens.distance8dp)),
            shape = RoundedCornerShape(MaterialTheme.dimens.distance8dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Black
            )
        ) {
            Text(
                modifier = Modifier.fillMaxSize(),
                text = item,
                color = Color.White,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
