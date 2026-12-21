package com.codelabs.platform.uikit.utils

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.codelabs.platform.uikit.compose.uimodel.TextUi
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun rememberShimmerBrush(
    baseColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    highlightColor: Color = lerp(baseColor, MaterialTheme.colorScheme.onSurface, 0.12f),
    targetValue: Float = 2500f
): Brush {
    val transition = rememberInfiniteTransition(label = "shimmer")

    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = targetValue,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1200,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translate"
    )

    return Brush.linearGradient(
        colors = listOf(
            baseColor,
            highlightColor,
            baseColor
        ),
        start = Offset(x = translateAnim.value - 1000f, y = 0f),
        end = Offset(x = translateAnim.value, y = 0f)
    )
}

@Composable
internal fun <T : Any> mockLazyPagingItems(
    items: List<T>,
    refreshState: LoadState = LoadState.NotLoading(endOfPaginationReached = false),
    appendState: LoadState = LoadState.NotLoading(endOfPaginationReached = false)
): LazyPagingItems<T> {
    val loadStates = LoadStates(
        refresh = refreshState,
        prepend = LoadState.NotLoading(endOfPaginationReached = false),
        append = appendState
    )

    val pagingDataFlow = remember(key1 =items, key2 = refreshState, key3 = appendState) {
        val pagingData = PagingData.from(data = items, sourceLoadStates = loadStates)
        MutableStateFlow(value = pagingData)
    }

    return pagingDataFlow.collectAsLazyPagingItems()
}

@Composable
fun TextUi.asString(): String {
    return if (count != null) {
        pluralStringResource(
            resId,
            count,
            *args.toTypedArray()
        )
    } else {
        stringResource(
            id = resId,
            *args.toTypedArray()
        )
    }
}
