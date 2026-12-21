package com.codelabs.platform.uikit.compose.ui.organisms.wrapper

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.compose.ui.atoms.LoadingIndicator
import com.codelabs.platform.uikit.compose.ui.molecules.ErrorMessage
import com.codelabs.platform.uikit.utils.mockLazyPagingItems


private data class DummyItem(val id: Int, val name: String)

@Preview(showBackground = true)
@Composable
private fun PreviewPagingInitialLoading() {
    MaterialTheme {
        val pagingItems = mockLazyPagingItems<DummyItem>(
            items = emptyList(),
            refreshState = LoadState.Loading
        )

        LazyPagingColumnWrapper(
            modifier = Modifier.fillMaxSize(),
            items = pagingItems,
            key = { it.id },
            emptyContent = { },
            itemContent = { }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewPagingInitialError() {
    MaterialTheme {
        val pagingItems = mockLazyPagingItems<DummyItem>(
            items = emptyList(),
            refreshState = LoadState.Error(error = RuntimeException("No Internet Connection"))
        )

        LazyPagingColumnWrapper(
            modifier = Modifier.fillMaxSize(),
            items = pagingItems,
            key = { it.id },
            emptyContent = { },
            itemContent = { }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewPagingEmptyState() {
    MaterialTheme {
        val pagingItems = mockLazyPagingItems<DummyItem>(
            items = emptyList(),
            refreshState = LoadState.NotLoading(endOfPaginationReached = true)
        )

        LazyPagingColumnWrapper(
            modifier = Modifier.fillMaxSize(),
            items = pagingItems,
            key = { it.id },
            emptyContent = {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No items found.")
                }
            },
            itemContent = { }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewPagingSuccessAndAppendLoading() {
    MaterialTheme {
        val list = List(size = 10) { DummyItem(id = it, name = "Item $it") }

        val pagingItems = mockLazyPagingItems(
            items = list,
            appendState = LoadState.Loading
        )

        LazyPagingColumnWrapper(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(all = MaterialTheme.dimens.distance16dp),
            items = pagingItems,
            key = { it.id },
            emptyContent = { },
            itemContent = { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.LightGray)
                        .padding(all = MaterialTheme.dimens.distance16dp)
                ) {
                    Text(text = item.name)
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewPagingSuccessAndAppendFailed() {
    MaterialTheme {
        val list = List(size = 10) { DummyItem(id = it, name = "Item $it") }

        val pagingItems = mockLazyPagingItems(
            items = list,
            appendState = LoadState.Error(error = Throwable(message = "Something happened."))
        )

        LazyPagingColumnWrapper(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(all = MaterialTheme.dimens.distance16dp),
            items = pagingItems,
            key = { it.id },
            emptyContent = { },
            appendLoading = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(all = MaterialTheme.dimens.distance16dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            },
            itemContent = { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.LightGray)
                        .padding(all = MaterialTheme.dimens.distance16dp)
                ) {
                    Text(text = item.name)
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewPagingRefreshingWithExistingList() {
    MaterialTheme {
        val list = List(size = 10) { DummyItem(id = it, name = "Item $it") }

        val pagingItems = mockLazyPagingItems(
            items = list,
            refreshState = LoadState.Loading
        )

        LazyPagingColumnWrapper(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(all = MaterialTheme.dimens.distance16dp),
            items = pagingItems,
            key = { it.id },
            emptyContent = { },
            appendLoading = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(all = MaterialTheme.dimens.distance16dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            },
            itemContent = { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.LightGray)
                        .padding(all = MaterialTheme.dimens.distance16dp)
                ) {
                    Text(text = item.name)
                }
            }
        )
    }
}

@Composable
fun <T : Any> LazyPagingColumnWrapper(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    shadowHeight: Dp = MaterialTheme.dimens.distance16dp,
    topShadowColor: Color = backgroundColor,
    bottomShadowColor: Color = backgroundColor,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    state: LazyListState = rememberLazyListState(),
    items: LazyPagingItems<T>,
    key: ((item: T) -> Any)? = null,
    verticalArrangement: Arrangement.Vertical =
        Arrangement.spacedBy(MaterialTheme.dimens.distance16dp),
    initialLoading: @Composable () -> Unit = { LoadingIndicator() },
    initialError: @Composable (Throwable, () -> Unit) -> Unit = { error, retry ->
        ErrorMessage(
            message = error.localizedMessage.orEmpty(),
            onClickRetry = retry
        )
    },
    emptyContent: @Composable () -> Unit,
    appendLoading: @Composable () -> Unit = { LoadingIndicator() },
    appendError: @Composable (Throwable, () -> Unit) -> Unit = { error, retry ->
        ErrorMessage(
            message = error.localizedMessage.orEmpty(),
            onClickRetry = retry
        )
    },
    itemContent: @Composable (T) -> Unit,
) {
    val loadState = items.loadState

    ShadowedLazyColumn(
        modifier = modifier.fillMaxSize(),
        backgroundColor = backgroundColor,
        shadowHeight = shadowHeight,
        topShadowColor = topShadowColor,
        bottomShadowColor = bottomShadowColor,
        state = state,
        verticalArrangement = verticalArrangement,
        contentPadding = contentPadding
    ) {
        when (val refresh = loadState.refresh) {
            is LoadState.Loading -> {
                item { initialLoading() }
            }

            is LoadState.Error -> {
                item { initialError(refresh.error) { items.retry() } }
            }

            is LoadState.NotLoading -> {
                if (items.itemCount == 0) {
                    item { emptyContent() }
                } else {
                    items(
                        count = items.itemCount,
                        key = items.itemKey(key)
                    ) { index ->
                        items[index]?.let { item ->
                            itemContent(item)
                        }
                    }

                    when (val append = loadState.append) {
                        is LoadState.Loading -> {
                            item { appendLoading() }
                        }

                        is LoadState.Error -> {
                            item { appendError(append.error) { items.retry() } }
                        }

                        else -> Unit
                    }
                }
            }
        }
    }
}
