package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.codelabs.platform.uikit.R
import com.codelabs.platform.uikit.compose.theme.dimens

@Preview(showBackground = true)
@Composable
private fun IconTwoLineListItemPreview() {
    Column {

        IconTwoLineListItem(
            title = "Text Only",
            value = "1.250.000"
        )

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            thickness = MaterialTheme.dimens.distance1dp
        )

        IconTwoLineListItem(
            iconRes = R.drawable.codelabs_uikit_ic_toast_error,
            title = "Icon Only",
            value = "400.000",
            indicatorRes = null
        )

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            thickness = MaterialTheme.dimens.distance1dp
        )

        IconTwoLineListItem(
            title = "Indicator Only",
            value = buildAnnotatedString {
                withStyle(
                    style = SpanStyle(
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    append("Rp ")
                }
                append("350.000")
            },
            indicatorRes = R.drawable.codelabs_uikit_ic_media_picker_delete
        )

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            thickness = MaterialTheme.dimens.distance1dp
        )

        IconTwoLineListItem(
            iconRes = R.drawable.codelabs_uikit_ic_toast_error,
            title = "Both",
            value = buildAnnotatedString {
                withStyle(
                    style = SpanStyle(
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    append("Target ")
                }
                append("500.000")
            },
            indicatorRes = R.drawable.codelabs_uikit_ic_media_picker_delete
        )
    }
}

@Composable
fun IconTwoLineListItem(
    modifier: Modifier = Modifier,
    iconRes: Int? = null,
    title: String,
    value: CharSequence,
    indicatorRes: Int? = null,
    horizontalPadding: Dp = MaterialTheme.dimens.distance16dp,
    verticalPadding: Dp = MaterialTheme.dimens.distance12dp,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .then(
                other = if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding( // Apply padding after clickable so the ripple and touch target cover the full row
                horizontal = horizontalPadding,
                vertical = verticalPadding
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (iconRes != null) {
            Icon(
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(1f),
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = Color.Unspecified
            )

            Spacer(modifier = Modifier.width(width = MaterialTheme.dimens.distance12dp))
        }

        Column(
            modifier = Modifier.weight(weight = 1f)
        ) {
            Text(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                text = title,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(height = MaterialTheme.dimens.distance4dp))

            /*
             * Doing this instead of placing `when` inside the `text` param
             * so Compose uses the correct `Text` overload.
             *
             * `CharSequence` does not automatically resolve to `AnnotatedString`,
             * which would cause styled spans to be ignored.
             */

            when (value) {
                is AnnotatedString -> Text(
                    modifier = modifier,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    text = value
                )

                else -> Text(
                    modifier = modifier,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    text = value.toString()
                )
            }
        }

        if (indicatorRes != null) {
            Spacer(modifier = Modifier.width(width = MaterialTheme.dimens.distance12dp))

            Icon(
                modifier = Modifier.size(size = MaterialTheme.dimens.distance24dp),
                painter = painterResource(id = indicatorRes),
                contentDescription = null,
                tint = Color.Unspecified
            )
        }
    }
}
