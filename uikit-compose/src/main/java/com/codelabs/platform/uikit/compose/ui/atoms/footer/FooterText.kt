package com.codelabs.platform.uikit.compose.ui.atoms.footer

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.compose.theme.dimens

@Composable
fun FooterText(
    text: String,
    onFooterClick: () -> Unit,
) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier
            .border(
                MaterialTheme.dimens.distance1dp,
                MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(
                    bottomStart = MaterialTheme.dimens.distance12dp,
                    bottomEnd = MaterialTheme.dimens.distance12dp
                )
            )
            .padding(
                vertical = MaterialTheme.dimens.distance12dp,
                horizontal = MaterialTheme.dimens.distance16dp
            )
            .height(MaterialTheme.dimens.distance36dp)
            .fillMaxWidth()
            .clickable {
                onFooterClick()
            }
    )
}

@Preview
@Composable
private fun FooterTextPreview() {
    FooterText(text = "Footer Text Preview") {

    }
}
