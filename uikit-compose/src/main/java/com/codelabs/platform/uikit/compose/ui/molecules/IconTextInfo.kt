package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.R
import com.codelabs.platform.uikit.compose.theme.dimens

@Composable
fun IconTextInfo(
    modifier: Modifier = Modifier,
    icon: Int,
    text: String
) {
    Row(
        modifier = modifier.padding(vertical = MaterialTheme.dimens.distance16dp),
        horizontalArrangement = Arrangement.spacedBy(
            MaterialTheme.dimens.distance8dp,
            alignment = Alignment.Start
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier.size(MaterialTheme.dimens.distance24dp),
            painter = painterResource(id = icon),
            contentDescription = null
        )
        Text(
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            fontWeight = FontWeight.Bold,
            text = text
        )
    }
}

@Preview
@Composable
private fun IconTextInfoPreview() {
    IconTextInfo(
        icon = R.drawable.codelabs_uikit_uikit_ic_filter,
        text = "IconTextInfo"
    )
}
