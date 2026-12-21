package com.codelabs.platform.uikit.compose.ui.organisms.tab

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.compose.theme.dimens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnderlineTabRow(
    modifier: Modifier = Modifier,
    titles: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    unselectedTabColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    if (titles.isEmpty()) return
    val activeIndex = selectedIndex.coerceIn(titles.indices)
    SecondaryTabRow(
        modifier = modifier,
        selectedTabIndex = activeIndex,
        containerColor = containerColor,
        indicator = {
            TabRowDefaults.SecondaryIndicator(
                modifier = Modifier.tabIndicatorOffset(activeIndex),
                color = selectedColor
            )
        },
        divider = {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    ) {
        titles.forEachIndexed { index, title ->
            val isSelected = activeIndex == index
            Tab(
                selected = isSelected,
                onClick = { onTabSelected(index) },
                text = {
                    Text(
                        text = title,
                        style = if (isSelected)
                            MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        else MaterialTheme.typography.bodyMedium,
                        color = if (isSelected) selectedColor else unselectedTabColor
                    )
                }
            )
        }
    }
}


@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF, name = "Underline Tab Row")
@Composable
private fun UnderlineTabRowPreview() {
    var selectedIndex by remember { mutableIntStateOf(0) }
    val dummyTitles = listOf("All", "Not Started", "In Progress")

    UnderlineTabRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = MaterialTheme.dimens.distance16dp),
        titles = dummyTitles,
        selectedIndex = selectedIndex,
        onTabSelected = { index ->
            selectedIndex = index
        }
    )
}
