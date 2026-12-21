package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow.Companion.Ellipsis
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.R
import com.codelabs.platform.uikit.compose.theme.dimens

@Preview(
    showBackground = true,
    name = "EN",
    locale = "en",
)
@Preview(
    showBackground = true,
    name = "ID",
    locale = "in",
)
@Composable
private fun ErrorMessagePreview() {
    ErrorMessage(
        message = "Failed to load note history. Please check your connection.",
        modifier = Modifier.fillMaxWidth(),
        onClickRetry = {}
    )
}

@Preview(
    showBackground = true,
    name = "EN",
    locale = "en",
)
@Preview(
    showBackground = true,
    name = "ID",
    locale = "in",
)
@Composable
private fun ErrorMessageLongTextPreview() {
    MaterialTheme {
        ErrorMessage(
            message = "Network timeout occurred while attempting to fetch note history from the server. Please verify your connection and try again.",
            modifier = Modifier.fillMaxWidth(),
            onClickRetry = {}
        )
    }
}

@Composable
fun ErrorMessage(
    message: String,
    modifier: Modifier = Modifier,
    onClickRetry: () -> Unit
) {
    Row(
        modifier = modifier.padding(all = MaterialTheme.dimens.distance10dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = Ellipsis
        )

        Spacer(modifier = Modifier.width(width = MaterialTheme.dimens.distance8dp))

        OutlinedButton(
            onClick = onClickRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text(text = stringResource(id = R.string.codelabs_uikit_text_retry))
        }
    }
}
