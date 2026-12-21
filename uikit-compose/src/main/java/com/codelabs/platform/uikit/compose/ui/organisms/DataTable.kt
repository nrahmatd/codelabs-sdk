package com.codelabs.platform.uikit.compose.ui.organisms

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.compose.ui.atoms.TableRow
import com.codelabs.platform.uikit.compose.ui.molecules.TextTableCell
import com.codelabs.platform.uikit.compose.ui.organisms.wrapper.LazyItemsWrapper

@Composable
fun <T> DataTable(
    data: List<T>,
    modifier: Modifier = Modifier,
    headerContent: @Composable RowScope.() -> Unit,
    rowContent: @Composable RowScope.(T) -> Unit
) {
    LazyItemsWrapper(
        modifier = modifier.fillMaxWidth(),
        isEmpty = false,
        isLoading = false,
        emptyScreen = {}
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                headerContent()
            }
        }

        items(data) { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                rowContent(item)
            }
        }
    }
}

@Composable
fun <T> SimpleDataTable(
    data: List<T>,
    modifier: Modifier = Modifier,
    headerContent: @Composable RowScope.() -> Unit,
    rowContent: @Composable RowScope.(T) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
    ) {
        TableRow {
            headerContent()
        }
        data.forEach { item ->
            TableRow {
                rowContent(item)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun DataTablePreview() {
    val sampleData = listOf(
        "MacBook Pro 14",
        "Magic Mouse",
        "USB-C Cable"
    )

    val col1Weight = 0.7f
    val col2Weight = 0.3f

    DataTable(
        data = sampleData,
        headerContent = {
            TextTableCell(
                isHeader = true,
                text = "Header",
                weight = col1Weight
            )
            TextTableCell(
                isHeader = true,
                text = "Header",
                weight = col2Weight
            )
        },
        rowContent = { item ->
            TextTableCell(
                text = item,
                weight = col1Weight
            )
            TextTableCell(
                text = item,
                weight = col2Weight,
                textAlign = TextAlign.End
            )
        }
    )
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun SimpleDataTablePreview() {
    val sampleData = listOf(
        "MacBook Pro 14",
        "Magic Mouse",
        "USB-C Cable"
    )

    val col1Weight = 0.7f
    val col2Weight = 0.3f

    SimpleDataTable(
        data = sampleData,
        headerContent = {
            TextTableCell(
                isHeader = true,
                text = "Header",
                weight = col1Weight
            )
            TextTableCell(
                isHeader = true,
                text = "Header",
                weight = col2Weight
            )
        },
        rowContent = { item ->
            TextTableCell(
                text = item,
                weight = col1Weight
            )
            TextTableCell(
                text = item,
                weight = col2Weight,
                textAlign = TextAlign.End
            )
        }
    )
}
