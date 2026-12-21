package com.codelabs.platform.uikit.compose.ui.organisms

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codelabs.platform.uikit.R
import com.codelabs.platform.uikit.compose.theme.dimens
import kotlinx.coroutines.delay

/**
 * An expandable search bar that animates between a collapsed icon state and an expanded text field state.
 * This is a fully controlled component that supports state hoisting and debouncing.
 *
 * @param expanded Controls whether the search bar is in its collapsed or expanded state.
 * @param onExpandedChange Lambda to request a change to the expanded state.
 * @param query The current text in the search bar.
 * @param onQueryChange Lambda to be invoked when the user types in the search bar.
 * @param onSearch Debounced lambda to be invoked when the query has settled.
 * @param placeHolder The placeholder text to display when the query is empty.
 */
@Composable
fun SearchBarExpandable(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    placeHolder: String = "Search...",
) {
    val currentOnSearch by rememberUpdatedState(onSearch)
    LaunchedEffect(query) {
        delay(300L)
        currentOnSearch(query)
    }

    Box(modifier = modifier) {
        AnimatedVisibility(
            visible = !expanded,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            CollapsedSearchButton(onClick = { onExpandedChange(true) })
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            ExpandedSearchBarContent(
                query = query,
                onQueryChange = onQueryChange,
                onClose = { onExpandedChange(false) },
                placeHolder = placeHolder,
            )
        }
    }
}

@Composable
private fun CollapsedSearchButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(MaterialTheme.dimens.distance56dp.coerceAtLeast(48.dp))
            .clickable { onClick() }
            .border(
                border = BorderStroke(width = MaterialTheme.dimens.distance1dp, color = MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(MaterialTheme.dimens.distance18dp)
            )
            .clip(RoundedCornerShape(MaterialTheme.dimens.distance18dp))
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.codelabs_uikit_ic_search_grey),
            contentDescription = stringResource(R.string.codelabs_uikit_text_desc_open_search),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ExpandedSearchBarContent(
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    placeHolder: String,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(MaterialTheme.dimens.distance56dp.coerceAtLeast(48.dp))
            .border(
                border = BorderStroke(
                    width = MaterialTheme.dimens.distance1dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                ),
                shape = RoundedCornerShape(MaterialTheme.dimens.distance18dp)
            )
            .clip(RoundedCornerShape(MaterialTheme.dimens.distance18dp))
            .background(color = MaterialTheme.colorScheme.surface)
            .padding(horizontal = MaterialTheme.dimens.distance8dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier.padding(start = MaterialTheme.dimens.distance8dp),
            painter = painterResource(R.drawable.codelabs_uikit_ic_search_grey),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        BasicTextField(
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .padding(horizontal = MaterialTheme.dimens.distance12dp),
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { innerTextField ->
                if (query.isEmpty()) {
                    Text(
                        text = placeHolder,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                innerTextField()
            }
        )
        IconButton(onClick = {
            if (query.isNotEmpty()) {
                onQueryChange("")
            } else {
                onClose()
            }
        }) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = stringResource(
                    if (query.isEmpty()) R.string.codelabs_uikit_close_search
                    else R.string.codelabs_uikit_clear_search,
                ),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchBarExpandableCollapsedPreview() {
    SearchBarExpandable(
        expanded = false,
        onExpandedChange = {},
        query = "",
        onQueryChange = {},
        onSearch = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun SearchBarExpandableExpandedPreview() {
    SearchBarExpandable(
        expanded = true,
        onExpandedChange = {},
        query = "Search query",
        onQueryChange = {},
        onSearch = {}
    )
}
