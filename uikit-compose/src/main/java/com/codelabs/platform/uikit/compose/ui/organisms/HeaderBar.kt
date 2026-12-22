package com.codelabs.platform.uikit.compose.ui.organisms

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.codelabs.platform.uikit.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeaderBar(
    modifier: Modifier = Modifier,
    title: String,
    textStyle: TextStyle = MaterialTheme.typography.titleLarge,
    elevation: Dp = 0.dp,
    showNavigationIcon: Boolean = true,
    onNavigateBackClick: () -> Unit = {},
    actionsButton: @Composable RowScope.() -> Unit = {},
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
) {
    HeaderBar(
        title = title,
        subtitle = null,
        modifier = modifier,
        textStyle = textStyle,
        elevation = elevation,
        onNavigateBack = onNavigateBackClick.takeIf { showNavigationIcon },
        actions = actionsButton,
        windowInsets = windowInsets,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeaderBar(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = MaterialTheme.typography.titleLarge,
    elevation: Dp = 0.dp,
    onNavigateBack: (() -> Unit)? = null,
    navigationContentDescription: String = stringResource(R.string.codelabs_uikit_back),
    actions: @Composable RowScope.() -> Unit = {},
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
) {
    Surface(modifier = modifier, shadowElevation = elevation) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface,
            ),
            title = {
                Column {
                    Text(title, style = textStyle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    subtitle?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            },
            navigationIcon = {
                onNavigateBack?.let {
                    IconButton(onClick = it) {
                        Icon(
                            painter = painterResource(R.drawable.codelabs_uikit_ic_arrow_left_black),
                            contentDescription = navigationContentDescription,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            },
            actions = actions,
            windowInsets = windowInsets,
        )
    }
}

/**
 * Top app bar with a centered title. The back action is shown only when [onNavigateBack] is set.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CenteredHeaderBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    navigationContentDescription: String = stringResource(R.string.codelabs_uikit_back),
    actions: @Composable RowScope.() -> Unit = {},
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
) {
    CenterAlignedTopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        modifier = modifier,
        navigationIcon = {
            if (onNavigateBack != null) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = navigationContentDescription,
                    )
                }
            }
        },
        actions = actions,
        windowInsets = windowInsets,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
        ),
    )
}
