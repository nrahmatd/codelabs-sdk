package com.codelabs.platform.uikit.compose.ui.organisms.wrapper

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.compose.ui.atoms.LoadingIndicator
import com.codelabs.platform.uikit.compose.ui.molecules.ErrorMessage
import com.codelabs.platform.uikit.compose.ui.organisms.EmptyScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * This is wrapper helper for generic LazyPagingItems with Loading and Empty State
 * Use EmptyScreen component for empty screen parameter
 * Default min height is defined to make sure circular loading is fully shown
 */
@Composable
fun LazyItemsWrapper(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    isLoading: Boolean,
    loadingScreen: @Composable () -> Unit = { LoadingIndicator() },
    isEmpty: Boolean,
    emptyScreen: @Composable () -> Unit,
    isSpaceBy: Boolean = false,
    verticalArrangement: Arrangement.Vertical =
        Arrangement.spacedBy(MaterialTheme.dimens.distance16dp),
    content: LazyListScope.() -> Unit,
) {
    when {
        isLoading -> {
           loadingScreen()
        }

        isEmpty -> {
            emptyScreen()
        }

        isSpaceBy -> {
            LazyColumn(
                modifier = modifier,
                state = state,
                verticalArrangement = verticalArrangement
            ) {
                content()
            }
        }

        else -> {
            LazyColumn(
                modifier = modifier,
                state = state,
            ) {
                content()
            }
        }
    }
}

/**
 * This is a simpler version of LazyPagingItemsWrapper with generic data type approach
 * Parameter `content` works like an adapter
 */
@Composable
fun <T : Any> SimpleLazyPagingItemsWrapper(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    items: LazyPagingItems<T>,
    isLoading: Boolean,
    loadingScreen: @Composable () -> Unit = { LoadingIndicator() },
    isEmpty: Boolean,
    emptyScreen: @Composable () -> Unit,
    content: @Composable (T) -> Unit,
) {
    LazyItemsWrapper(
        modifier = modifier,
        state = state,
        isLoading = isLoading,
        loadingScreen = loadingScreen,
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

@Preview(showBackground = true)
@Composable
private fun LazyColumnWrapperPreview() {
    val exampleTextList = Helper.exampleTextList
    LazyItemsWrapper(
        modifier = Modifier.fillMaxSize(),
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
                if (exampleTextList[it] % 2 > 0) {
                    Text("Number ${exampleTextList[it]}")
                }
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun SimpleLazyPagingItemsWrapperPreview() {
    var isLoading by remember { mutableStateOf(true) }
    Helper.fillData()
    val exampleTextList: LazyPagingItems<Int> = Helper.data.collectAsLazyPagingItems()
    SimpleLazyPagingItemsWrapper(
        modifier = Modifier.fillMaxSize(),
        items = exampleTextList,
        isLoading = isLoading,
        isEmpty = false,
        emptyScreen = {
            EmptyScreen(
                imageId = R.drawable.codelabs_uikit_uikit_ic_cart,
                title = "Empty Title",
                subtitle = "Empty Subtitle"
            )
        },
        content = {
            Text("Number $it")
        }
    )

    Handler(Looper.getMainLooper()).postDelayed({
        isLoading = false
    }, 1000)
}

private object Helper {
    private val _data = MutableStateFlow(PagingData.empty<Int>())
    val data: StateFlow<PagingData<Int>> get() = _data

    val exampleTextList = listOf(1, 2, 3, 4, 5)

    fun fillData() {
        _data.value = PagingData.from(
            exampleTextList
        )
    }
}
