package com.codelabs.platform.uikit.compose.ui.organisms.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.codelabs.platform.uikit.compose.ui.atoms.button.PrimaryButton
import com.codelabs.platform.uikit.compose.ui.atoms.button.QuaternaryButton

@Composable
fun ConfirmationDialog(
    dialogTitle: String,
    onConfirmation: () -> Unit,
    onDismiss: () -> Unit,
    positiveButtonTitle: String,
    negativeButtonTitle: String
) {
    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surface,
        onDismissRequest = {
            onDismiss()
        },
        title = {
            Text(
                text = dialogTitle,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                PrimaryButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = positiveButtonTitle
                ) {
                    onConfirmation()
                }

                QuaternaryButton(
                    modifier = Modifier.fillMaxWidth(),
                    buttonColors = ButtonDefaults.buttonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    text = negativeButtonTitle
                ) {
                    onDismiss()
                }
            }
        },
    )
}
