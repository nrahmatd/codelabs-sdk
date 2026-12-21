package com.codelabs.platform.uikit.compose.ui.atoms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.codelabs.platform.uikit.compose.theme.dimens

@Preview(showBackground = true)
@Composable
private fun CountBadgePreview() {
    Column(
        modifier = Modifier.padding(all = MaterialTheme.dimens.distance16dp),
        verticalArrangement = Arrangement.spacedBy(
            space = MaterialTheme.dimens.distance12dp
        )
    ) {
        CountBadge(
            count = "3"
        )

        CountBadge(
            count = "12"
        )

        CountBadge(
            count = "99+",
            backgroundColor = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun CountBadge(
    modifier: Modifier = Modifier,
    count: String,
    size: Dp = MaterialTheme.dimens.distance24dp,
    backgroundColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    Box(
        modifier = modifier
            .size(size)
            .background(
                color = backgroundColor,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = count,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = contentColor,
            maxLines = 1
        )
    }
}
