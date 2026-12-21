package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.compose.theme.Red500
import com.codelabs.platform.uikit.compose.theme.White
import com.codelabs.platform.uikit.compose.theme.dimens

@Composable
fun TextTag(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    icon: Int? = null,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .height(MaterialTheme.dimens.distance35dp)
            .padding(
                vertical = MaterialTheme.dimens.distance6dp,
                horizontal = MaterialTheme.dimens.distance20dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                modifier = Modifier.padding(end = MaterialTheme.dimens.distance6dp),
                painter = painterResource(id = icon),
                contentDescription = null,
                tint = contentColor
            )
        }

        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        )
    }
}

@Preview
@Composable
private fun TextTagPreview() {
    TextTag(
        label = "TextTag", containerColor = Red500, contentColor = White
    )
}
