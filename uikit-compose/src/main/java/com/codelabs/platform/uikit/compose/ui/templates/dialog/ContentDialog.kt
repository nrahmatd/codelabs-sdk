package com.codelabs.platform.uikit.compose.ui.templates.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.codelabs.platform.uikit.compose.theme.UiKitTheme

/**
 * Dialog with a title, scrollable custom [content] and up to two text actions. A button is shown only
 * when its text is set. [onDismissButtonClick] defaults to [onDismissRequest] and can differ, for
 * example to step back inside the dialog.
 */
@Composable
fun ContentDialog(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dismissText: String? = null,
    onDismissButtonClick: () -> Unit = onDismissRequest,
    confirmText: String? = null,
    onConfirm: () -> Unit = {},
    confirmEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(UiKitTheme.spacing.inlineGap),
                content = content,
            )
        },
        confirmButton = {
            if (confirmText != null) {
                TextButton(onClick = onConfirm, enabled = confirmEnabled) { Text(confirmText) }
            }
        },
        dismissButton = dismissText?.let {
            { TextButton(onClick = onDismissButtonClick) { Text(it) } }
        },
    )
}
