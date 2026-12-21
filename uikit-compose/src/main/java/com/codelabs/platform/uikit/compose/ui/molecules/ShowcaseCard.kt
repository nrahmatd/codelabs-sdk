package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.codelabs.platform.uikit.R
import com.codelabs.platform.uikit.compose.theme.White
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.compose.ui.atoms.InfoBadge
import com.codelabs.platform.uikit.compose.ui.atoms.UiImage
import com.codelabs.platform.uikit.compose.uimodel.ImageSource
import com.codelabs.platform.uikit.compose.uimodel.InfoBadgeUi
import com.codelabs.platform.uikit.compose.uimodel.ShowcaseItemUi
import com.codelabs.platform.uikit.compose.uimodel.TextUi

@Preview
@Composable
private fun ShowcaseCardPreview() {
    Column(
        modifier = Modifier
            .padding(all = MaterialTheme.dimens.distance16dp),
        verticalArrangement = Arrangement.spacedBy(
            space = MaterialTheme.dimens.distance12dp
        )
    ) {

        ShowcaseCard(
            modifier = Modifier.fillMaxWidth(),
            data = ShowcaseItemUi(
                image = ImageSource.Drawable(
                    resId = android.R.drawable.ic_menu_gallery
                ),
                code = "ARC-300330",
                title = "AHH Richeese 20gr title max 2 baris",
                price = "Rp1.600",
                badge = InfoBadgeUi(
                    backgroundColor = MaterialTheme.colorScheme.primary,
                    text = TextUi(
                        resId = R.string.codelabs_uikit_text_retry,
                    ),
                    textColor = White,
                    icon = ImageSource.Icon(
                        resId = android.R.drawable.star_on,
                        tint = White
                    )
                )
            )
        )

        ShowcaseCard(
            modifier = Modifier.fillMaxWidth(),
            data = ShowcaseItemUi(
                image = ImageSource.Icon(
                    resId = android.R.drawable.ic_dialog_info
                ),
                code = "WFR-500",
                title = "Wafer Coklat Extra Panjang Namanya Berulang Ulang Ulang Ulang Terus Ulang Ulang Ulang Lagi Ulang Ulang Ulang Terus",
                price = "Rp2.000",
                badge = InfoBadgeUi(
                    backgroundColor = Color.Red,
                    text = TextUi(
                        resId = R.string.codelabs_uikit_text_desc_open_search,
                    ),
                    textColor = White,
                )
            ),
        )

        ShowcaseCard(
            modifier = Modifier.fillMaxWidth(),
            data = ShowcaseItemUi(
                image = ImageSource.Url(
                    value = "https://example.com/preview"
                ),
                code = "SIP-E01K",
                title = "Susu Instant Powder 1Kg",
                price = "Rp12.500",
                badge = InfoBadgeUi(
                    backgroundColor = MaterialTheme.colorScheme.primary,
                    text = TextUi(
                        resId = R.string.codelabs_uikit_text_no_attachment,
                    ),
                    textColor = White,
                )
            ),
        )

        ShowcaseCard(
            modifier = Modifier.fillMaxWidth(),
            data = ShowcaseItemUi(
                image = ImageSource.Icon(
                    resId = android.R.drawable.ic_dialog_info
                ),
                code = "WFR-500",
                title = "Wafer Coklat Extra Panjang Namanya Berulang Ulang Ulang Ulang Terus Ulang Ulang Ulang Lagi Ulang Ulang Ulang Terus",
                price = "Rp2.000",
            ),
            priceTextShown = false,
        )
    }
}

@Composable
fun ShowcaseCard(
    modifier: Modifier = Modifier,
    imageModifier: Modifier = Modifier
        .fillMaxWidth()
        .height(height = MaterialTheme.dimens.distance144dp),
    data: ShowcaseItemUi,
    cardBackground: Color = MaterialTheme.colorScheme.surface,
    cardCornerRadius: Dp = MaterialTheme.dimens.distance16dp,
    cardBorderStroke: Dp = MaterialTheme.dimens.distance1dp,
    cardBorderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    elevation: Dp = MaterialTheme.dimens.distance0dp,
    codeTextStyle: TextStyle = MaterialTheme.typography.bodySmall,
    codeTextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    titleTextStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    titleTextColor: Color = MaterialTheme.colorScheme.onSurface,
    titleTextMinLines: Int = 2,
    titleTextMaxLines: Int = 2,
    titleTextOverflow: TextOverflow = TextOverflow.Ellipsis,
    priceTextStyle: TextStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
    priceTextColor: Color = MaterialTheme.colorScheme.onSurface,
    priceTextShown: Boolean = true,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(size = cardCornerRadius),
        colors = CardDefaults.cardColors(
            containerColor = cardBackground
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = elevation
        ),
        border = BorderStroke(
            width = cardBorderStroke,
            color = cardBorderColor
        )
    ) {
        Column(modifier = Modifier) {

            Box(modifier = Modifier) {
                UiImage(
                    modifier = imageModifier,
                    source = data.image,
                    contentScale = ContentScale.Fit
                )

                data.badge?.let { badge ->
                    InfoBadge(
                        modifier = Modifier
                            .align(alignment = Alignment.TopEnd)
                            .padding(
                                top = MaterialTheme.dimens.distance8dp,
                                end = MaterialTheme.dimens.distance8dp
                            ),
                        backgroundColor = badge.backgroundColor,
                        icon = badge.icon,
                        textUi = badge.text,
                        textColor = badge.textColor
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                thickness = MaterialTheme.dimens.distance1dp
            )

            Spacer(Modifier.height(height = MaterialTheme.dimens.distance12dp))

            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.dimens.distance12dp),
                text = data.code,
                style = codeTextStyle,
                color = codeTextColor
            )

            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.dimens.distance12dp),
                text = data.title,
                style = titleTextStyle,
                color = titleTextColor,
                minLines = titleTextMinLines,
                maxLines = titleTextMaxLines,
                overflow = titleTextOverflow
            )

            if (priceTextShown) {
                Spacer(Modifier.height(height = MaterialTheme.dimens.distance8dp))

                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MaterialTheme.dimens.distance12dp),
                    text = data.price,
                    style = priceTextStyle,
                    color = priceTextColor
                )
            }

            Spacer(Modifier.height(height = MaterialTheme.dimens.distance12dp))
        }
    }
}
