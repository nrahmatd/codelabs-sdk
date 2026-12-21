package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import com.codelabs.platform.uikit.R
import com.codelabs.platform.uikit.compose.enums.NoticeType
import com.codelabs.platform.uikit.compose.theme.UiKitStatus
import com.codelabs.platform.uikit.compose.theme.UiKitTheme
import com.codelabs.platform.uikit.compose.theme.colors
import com.codelabs.platform.uikit.compose.theme.dimens

@Preview(showBackground = true)
@Composable
private fun NoticeCardPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = MaterialTheme.dimens.distance16dp),
            verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.dimens.distance12dp)
        ) {

            // Alert
            NoticeCard(
                type = NoticeType.ALERT,
                iconRes = R.drawable.codelabs_uikit_ic_close,
                text = buildAnnotatedString {
                    append("Pesanan Terakhir ")
                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        append("1 bulan lalu")
                    }
                }
            )

            NoticeCard(
                type = NoticeType.ALERT,
                iconRes = R.drawable.codelabs_uikit_ic_close,
                text = buildAnnotatedString {
                    append("Pesanan Terakhir ")
                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        append("1 bulan lalu")
                    }
                },
                withVerticalBorder = false
            )

            // Info
            NoticeCard(
                type = NoticeType.INFO,
                iconRes = R.drawable.codelabs_uikit_ic_close,
                text = buildAnnotatedString {
                    append("Pesanan Terakhir ")
                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        append("10 hari lalu")
                    }
                }
            )

            NoticeCard(
                type = NoticeType.INFO,
                iconRes = R.drawable.codelabs_uikit_ic_close,
                text = buildAnnotatedString {
                    append("Pesanan Terakhir ")
                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        append("10 hari lalu")
                    }
                },
                withVerticalBorder = false
            )

            // Warning
            NoticeCard(
                type = NoticeType.WARNING,
                iconRes = R.drawable.codelabs_uikit_ic_close,
                text = buildAnnotatedString {
                    append("Pesanan Terakhir ")
                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        append("20 hari lalu")
                    }
                }
            )

            NoticeCard(
                type = NoticeType.WARNING,
                iconRes = R.drawable.codelabs_uikit_ic_close,
                text = buildAnnotatedString {
                    append("Pesanan Terakhir ")
                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        append("20 hari lalu")
                    }
                },
                withVerticalBorder = false
            )
        }
    }
}


@Composable
fun NoticeCard(
    modifier: Modifier = Modifier,
    type: NoticeType,
    @DrawableRes iconRes: Int,
    text: AnnotatedString,
    horizontalPadding: Dp = UiKitTheme.spacing.itemGap,
    verticalPadding: Dp = UiKitTheme.spacing.inlineGap,
    withVerticalBorder: Boolean = true,
) {
    val status = when (type) {
        NoticeType.ALERT -> UiKitStatus.Error
        NoticeType.INFO -> UiKitStatus.Info
        NoticeType.WARNING -> UiKitStatus.Warning
    }
    NoticeCard(
        status = status,
        text = text,
        modifier = modifier,
        icon = {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        },
        horizontalPadding = horizontalPadding,
        verticalPadding = verticalPadding,
        showDividers = withVerticalBorder,
    )
}

@Composable
fun NoticeCard(
    status: UiKitStatus,
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: @Composable (() -> Unit)? = null,
    action: @Composable (() -> Unit)? = null,
    horizontalPadding: Dp = UiKitTheme.spacing.cardPadding,
    verticalPadding: Dp = UiKitTheme.spacing.itemGap,
    showDividers: Boolean = false,
) {
    val colors = status.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.container,
        contentColor = colors.content,
    ) {
        Column {
            if (showDividers) HorizontalDivider(color = colors.content)
            Row(
                modifier = Modifier.padding(horizontal = horizontalPadding, vertical = verticalPadding),
                horizontalArrangement = Arrangement.spacedBy(UiKitTheme.spacing.inlineGap),
                verticalAlignment = Alignment.Top,
            ) {
                icon?.invoke()
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(UiKitTheme.spacing.compactGap),
                ) {
                    title?.let { Text(it, style = MaterialTheme.typography.titleSmall) }
                    Text(text, style = MaterialTheme.typography.bodyMedium)
                    action?.invoke()
                }
            }
            if (showDividers) HorizontalDivider(color = colors.content)
        }
    }
}
