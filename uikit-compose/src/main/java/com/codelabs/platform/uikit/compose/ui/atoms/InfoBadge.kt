package com.codelabs.platform.uikit.compose.ui.atoms

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.R
import com.codelabs.platform.uikit.compose.theme.White
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.compose.uimodel.ImageSource
import com.codelabs.platform.uikit.compose.uimodel.TextUi
import com.codelabs.platform.uikit.utils.asString

@Preview(showBackground = true)
@Composable
private fun InfoBadgePreview() {
    Column(
        modifier = Modifier.padding(all = MaterialTheme.dimens.distance16dp),
        verticalArrangement = Arrangement.spacedBy(
            space = MaterialTheme.dimens.distance12dp
        )
    ) {
        InfoBadge(
            modifier = Modifier,
            backgroundColor = MaterialTheme.colorScheme.primary,
            textUi = TextUi(
                resId =  R.string.codelabs_uikit_text_retry,
            ),
            textColor = White
        )
        InfoBadge(
            modifier = Modifier,
            backgroundColor = MaterialTheme.colorScheme.primary,
            icon = ImageSource.Drawable(
                resId = R.drawable.codelabs_uikit_ic_close
            ),
            textUi = TextUi(
                resId = R.string.codelabs_uikit_text_retry,
            ),
            textColor = White
        )
    }
}

@Composable
fun InfoBadge(
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    icon: ImageSource? = null,
    textUi: TextUi,
    textColor: Color,
) {
    Row(
        modifier = modifier
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(size = MaterialTheme.dimens.distance24dp)
            )
            .padding(
                horizontal = MaterialTheme.dimens.distance12dp,
                vertical = MaterialTheme.dimens.distance8dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        icon?.let { iconSource ->
            UiImage(
                modifier = Modifier.size(MaterialTheme.dimens.distance16dp),
                source = iconSource
            )
            Spacer(modifier = Modifier.width(MaterialTheme.dimens.distance4dp))
        }
        Text(
            text = textUi.asString(),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = textColor
        )
    }
}
