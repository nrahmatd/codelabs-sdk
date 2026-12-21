package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import com.codelabs.platform.uikit.compose.theme.Orange100
import com.codelabs.platform.uikit.compose.theme.dimens

@Composable
fun IconTextBanner(
    modifier: Modifier = Modifier,
    icon: Int,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    text: String
) {
    Row(
        modifier = modifier
            .background(color = Orange100)
            .padding(
                vertical = MaterialTheme.dimens.distance12dp,
                horizontal = MaterialTheme.dimens.distance16dp
            ),
        horizontalArrangement = Arrangement.Start,
    ) {
        Box(modifier = Modifier.padding(top = MaterialTheme.dimens.distance2dp)) {
            Image(
                modifier = Modifier
                    .size(size = MaterialTheme.dimens.distance20dp),
                painter = painterResource(id = icon),
                contentDescription = null
            )
        }
        Text(
            modifier = Modifier.padding(start = MaterialTheme.dimens.distance8dp),
            style = textStyle,
            text = text
        )
    }
}
