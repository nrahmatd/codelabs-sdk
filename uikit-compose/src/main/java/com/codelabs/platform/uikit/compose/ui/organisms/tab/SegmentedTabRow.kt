package com.codelabs.platform.uikit.compose.ui.organisms.tab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.compose.theme.dimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SegmentedTabRow(
    titles: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    selectedTabColor: Color = MaterialTheme.colorScheme.primaryContainer,
    unselectedTabColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    selectedTextColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    unselectedTextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    if (titles.isEmpty()) return
    val activeIndex = selectedIndex.coerceIn(titles.indices)

    PrimaryTabRow(
        modifier = modifier
            .clip(RoundedCornerShape(MaterialTheme.dimens.distance8dp))
            .height(MaterialTheme.dimens.distance64dp),
        selectedTabIndex = activeIndex,
        containerColor = containerColor,
        indicator = {},
        divider = {}
    ) {
        titles.forEachIndexed { index, title ->
            val isSelected = activeIndex == index

            Tab(
                selected = isSelected,
                onClick = { onTabSelected(index) },
                modifier = Modifier
                    .padding(MaterialTheme.dimens.distance4dp)
                    .clip(RoundedCornerShape(MaterialTheme.dimens.distance8dp))
                    .background(if (isSelected) selectedTabColor else unselectedTabColor)
                    .height(MaterialTheme.dimens.distance56dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isSelected) selectedTextColor else unselectedTextColor,
                )
            }
        }
    }
}

@Preview()
@Composable
private fun PreviewSegmentedTabRow() {
    var selectedIndex by remember { mutableIntStateOf(0) }
    Box(modifier = Modifier.padding(MaterialTheme.dimens.distance16dp)) {
        SegmentedTabRow(
            titles = listOf("Applied (12)", "Available (5)"),
            selectedIndex = selectedIndex,
            onTabSelected = { newIndex ->
                selectedIndex = newIndex
            }
        )
    }
}
