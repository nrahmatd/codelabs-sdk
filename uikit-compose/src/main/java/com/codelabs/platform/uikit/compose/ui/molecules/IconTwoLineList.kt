package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.codelabs.platform.uikit.R
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.compose.uimodel.IconTwoLineItemUi

@Preview(showBackground = true)
@Composable
private fun IconTwoLineListPreview() {
    IconTwoLineList(
        items = listOf(
            IconTwoLineItemUi(
                title = "Text Only",
                value = AnnotatedString(text = "1.250.000")
            ),
            IconTwoLineItemUi(
                iconRes = R.drawable.codelabs_uikit_ic_toast_error,
                title = "Icon Only",
                value = AnnotatedString(text = "400.000")
            ),
            IconTwoLineItemUi(
                title = "Indicator Only",
                value = buildAnnotatedString {
                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        append("Target ")
                    }
                    append("350.000")
                },
                indicatorRes = R.drawable.codelabs_uikit_ic_media_picker_delete
            )
        ),
    )
}

@Composable
fun IconTwoLineList(
    modifier: Modifier = Modifier,
    items: List<IconTwoLineItemUi>,
    withDivider: Boolean = true,
    itemHorizontalPadding: Dp = MaterialTheme.dimens.distance16dp,
    itemVerticalPadding: Dp = MaterialTheme.dimens.distance12dp,
    isItemClickable: (index: Int, item: IconTwoLineItemUi) -> Boolean = { _, _ -> false },
    onItemClick: (index: Int, item: IconTwoLineItemUi) -> Unit = { _, _ -> }
) {
    Column(modifier = modifier) {
        items.forEachIndexed { index, item ->
            IconTwoLineListItem(
                iconRes = item.iconRes,
                title = item.title,
                value = item.value,
                indicatorRes = item.indicatorRes,
                horizontalPadding = itemHorizontalPadding,
                verticalPadding = itemVerticalPadding,
                onClick = if (isItemClickable(index, item)) {
                    { onItemClick(index, item) }
                } else null
            )

            if (withDivider && index < items.lastIndex) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    thickness = MaterialTheme.dimens.distance1dp
                )
            }
        }
    }
}
