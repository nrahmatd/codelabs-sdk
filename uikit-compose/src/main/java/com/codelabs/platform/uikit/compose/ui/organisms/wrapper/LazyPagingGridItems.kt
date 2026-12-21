package com.codelabs.platform.uikit.compose.ui.organisms.wrapper

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.codelabs.platform.uikit.R
import com.codelabs.platform.uikit.compose.ui.organisms.EmptyScreen
import com.codelabs.platform.uikit.compose.ui.molecules.ErrorMessage
import com.codelabs.platform.uikit.compose.ui.atoms.LoadingIndicator
import com.codelabs.platform.uikit.compose.theme.dimens
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * This is wrapper helper for generic LazyItemsGridWrapper with Loading and Empty State
 * Use EmptyScreen component for empty screen parameter
 * Default min height is define to make sure circular loading is fully shown
 */
@Composable
fun LazyItemsGridWrapper(
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(),
    contentPadding: PaddingValues = PaddingValues(
        horizontal = MaterialTheme.dimens.distance8dp,
        vertical = MaterialTheme.dimens.distance8dp,
    ),
    reverseLayout: Boolean = false,
    verticalArrangement: Arrangement.Vertical =
        if (!reverseLayout) Arrangement.Top else Arrangement.Bottom,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    column: Int,
    userScrollEnabled: Boolean = true,
    isLoading: Boolean,
    isEmpty: Boolean,
    emptyScreen: @Composable () -> Unit,
    content: LazyGridScope.() -> Unit
) {
    when {
        isLoading -> {
            LoadingIndicator()
        }

        isEmpty -> {
            emptyScreen()
        }

        else -> {
            LazyVerticalGrid(
                state = state,
                modifier = modifier,
                columns = GridCells.Fixed(column),
                contentPadding = contentPadding,
                reverseLayout = reverseLayout,
                verticalArrangement = verticalArrangement,
                horizontalArrangement = horizontalArrangement,
                userScrollEnabled = userScrollEnabled
            ) {
                content()
            }
        }
    }
}

/**
 * This is a simpler version of LazyItemsGridWrapper with generic data type approach
 * Parameter `content` works like an adapter
 */
@Composable
fun <T : Any> SimpleLazyPagingGridItemsWrapper(
    modifier: Modifier = Modifier,
    items: LazyPagingItems<T>,
    state: LazyGridState = rememberLazyGridState(),
    contentPadding: PaddingValues = PaddingValues(
        horizontal = MaterialTheme.dimens.distance8dp,
        vertical = MaterialTheme.dimens.distance8dp,
    ),
    reverseLayout: Boolean = false,
    verticalArrangement: Arrangement.Vertical =
        if (!reverseLayout) Arrangement.Top else Arrangement.Bottom,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    column: Int,
    userScrollEnabled: Boolean = true,
    isLoading: Boolean,
    isEmpty: Boolean,
    emptyScreen: @Composable () -> Unit,
    content: @Composable (T) -> Unit
) {
    LazyItemsGridWrapper(
        modifier = modifier,
        state = state,
        contentPadding = contentPadding,
        reverseLayout = reverseLayout,
        verticalArrangement = verticalArrangement,
        horizontalArrangement = horizontalArrangement,
        column = column,
        userScrollEnabled = userScrollEnabled,
        isLoading = isLoading,
        isEmpty = isEmpty,
        emptyScreen = emptyScreen,
        content = {
            items(items.itemCount) { index ->
                items[index]?.let {
                    content(it)
                }
            }
            items.apply {
                when {
                    loadState.append is LoadState.Loading -> {
                        item { LoadingIndicator() }
                        item { Spacer(Modifier.height(MaterialTheme.dimens.distance8dp)) }
                    }

                    loadState.refresh is LoadState.Error -> {
                        val e = items.loadState.refresh as LoadState.Error
                        item {
                            ErrorMessage(
                                modifier = Modifier,
                                message = e.error.localizedMessage!!,
                                onClickRetry = { retry() }
                            )
                        }
                    }
                }
            }
        }
    )
}

@Preview
@Composable
private fun LazyItemsGridWrapperPreview() {
    val exampleTextList = DataHelper.exampleTextList
    LazyItemsGridWrapper(
        modifier = Modifier,
        contentPadding = PaddingValues(
            horizontal = MaterialTheme.dimens.distance8dp,
            vertical = MaterialTheme.dimens.distance8dp,
        ),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.distance16dp),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.distance16dp),
        column = 2,
        isLoading = false,
        isEmpty = false,
        emptyScreen = {
            EmptyScreen(
                imageId = R.drawable.codelabs_uikit_uikit_ic_cart,
                title = "Empty Title",
                subtitle = "Empty Subtitle"
            )
        },
        content = {
            items(exampleTextList.size) {
                Text("Number ${exampleTextList[it]}")
            }
        },
    )
}

@Preview
@Composable
private fun SimpleLazyPagingGridItemsWrapperPreview() {
    var isLoading by remember { mutableStateOf(true) }
    DataHelper.fillData()
    val exampleTextList: LazyPagingItems<Int> = DataHelper.data.collectAsLazyPagingItems()
    SimpleLazyPagingGridItemsWrapper(
        items = exampleTextList,
        isLoading = isLoading,
        isEmpty = false,
        contentPadding = PaddingValues(
            horizontal = MaterialTheme.dimens.distance8dp,
            vertical = MaterialTheme.dimens.distance8dp,
        ),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.distance16dp),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.distance16dp),
        column = 2,
        emptyScreen = {
            EmptyScreen(
                imageId = R.drawable.codelabs_uikit_uikit_ic_cart,
                title = "Empty Title",
                subtitle = "Empty Subtitle"
            )
        },
        content = {
            Text("Number $it")
        },
    )

    Handler(Looper.getMainLooper()).postDelayed({
        isLoading = false
    }, 1000)
}

private object DataHelper {
    private val _data = MutableStateFlow(PagingData.empty<Int>())
    val data: StateFlow<PagingData<Int>> get() = _data

    val exampleTextList = listOf(1, 2, 3, 4, 5)

    fun fillData() {
        _data.value = PagingData.from(
            exampleTextList
        )
    }
}
