package com.codelabs.platform.uikit.compose.ui.templates.dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.codelabs.platform.uikit.compose.theme.dimens

@Composable
fun RationaleDialog(
    title: String,
    subtitle: String,
    positiveButtonTitle: String,
    onCancelClick: () -> Unit,
    onAllowClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.dimens.distance16dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(MaterialTheme.dimens.distance32dp))
        Row {
            Spacer(Modifier.weight(1f))
            Text(
                modifier = Modifier.clickable {
                    onCancelClick()
                },
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(MaterialTheme.dimens.distance24dp))
            Text(
                modifier = Modifier.clickable {
                    onAllowClick()
                },
                text = positiveButtonTitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
