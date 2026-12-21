package com.codelabs.platform.uikit.compose.ui.organisms.wrapper

import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.codelabs.platform.uikit.compose.theme.dimens

@Preview(showBackground = true)
@Composable
private fun ShadowedLazyColumnPreview() {
    val state: LazyListState = rememberLazyListState()

    MaterialTheme {

        ShadowedLazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = state,
        ) {
            items(count = 40) { index: Int ->
                Text(
                    text = "Item #$index",
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = MaterialTheme.colorScheme.surface)
                        .height(height = MaterialTheme.dimens.distance16dp * 2),
                )
            }
        }
    }
}

@Composable
fun ShadowedLazyColumn(
    modifier: Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    shadowHeight: Dp = MaterialTheme.dimens.distance16dp,
    topShadowColor: Color = backgroundColor,
    bottomShadowColor: Color = backgroundColor,
    state: LazyListState,
    contentPadding: PaddingValues = PaddingValues(all = 0.dp),
    reverseLayout: Boolean = false,
    verticalArrangement: Arrangement.Vertical =
        if (!reverseLayout) Arrangement.Top else Arrangement.Bottom,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    flingBehavior: FlingBehavior = ScrollableDefaults.flingBehavior(),
    userScrollEnabled: Boolean = true,
    overscrollEffect: OverscrollEffect? = rememberOverscrollEffect(),
    content: LazyListScope.() -> Unit,
) {
    val showTopShadow by remember(key1 = state) {
        derivedStateOf {
            state.firstVisibleItemIndex > 0 ||
                    state.firstVisibleItemScrollOffset > 0
        }
    }

    val showBottomShadow by remember(key1 = state) {
        derivedStateOf {
            val layoutInfo = state.layoutInfo
            val totalItemsCount = layoutInfo.totalItemsCount

            if (totalItemsCount == 0) return@derivedStateOf false

            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()
                ?: return@derivedStateOf false

            val isLastItem = lastVisibleItem.index == totalItemsCount - 1

            val viewportEnd = layoutInfo.viewportEndOffset - layoutInfo.afterContentPadding

            val isFullyVisible = lastVisibleItem.offset + lastVisibleItem.size <= viewportEnd

            !(isLastItem && isFullyVisible)
        }
    }

    Box(modifier = modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = state,
            contentPadding = contentPadding,
            reverseLayout = reverseLayout,
            verticalArrangement = verticalArrangement,
            horizontalAlignment = horizontalAlignment,
            flingBehavior = flingBehavior,
            userScrollEnabled = userScrollEnabled,
            overscrollEffect = overscrollEffect,
            content = content,
        )

        if (showTopShadow) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height = shadowHeight)
                    .align(alignment = Alignment.TopCenter)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                topShadowColor,
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
        }

        if (showBottomShadow) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height = shadowHeight)
                    .align(alignment = Alignment.BottomCenter)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                bottomShadowColor,
                            ),
                        ),
                    ),
            )
        }
    }
}
