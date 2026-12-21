package com.codelabs.platform.uikit.compose.ui.organisms.tab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.codelabs.platform.uikit.compose.theme.UiKitTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T : Any> ScrollableTabs(
    tabs: List<T>,
    selected: T,
    label: (T) -> String,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable ((T) -> Unit)? = null,
) {
    if (tabs.isEmpty()) return
    val activeIndex = tabs.indexOf(selected).coerceAtLeast(0)
    PrimaryScrollableTabRow(
        selectedTabIndex = activeIndex,
        modifier = modifier,
        edgePadding = UiKitTheme.spacing.screenInset,
    ) {
        tabs.forEachIndexed { index, tab ->
            key(tab) {
                Tab(
                    selected = index == activeIndex,
                    onClick = { onSelected(tab) },
                    text = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(UiKitTheme.spacing.compactGap),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(label(tab))
                            trailing?.invoke(tab)
                        }
                    },
                )
            }
        }
    }
}
