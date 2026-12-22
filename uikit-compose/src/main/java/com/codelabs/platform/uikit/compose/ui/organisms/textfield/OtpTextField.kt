package com.codelabs.platform.uikit.compose.ui.organisms.textfield

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.codelabs.platform.uikit.compose.theme.dimens

/**
 * OtpTextFieldComponent is a composable used for entering One-Time Password (OTP) codes.
 * It displays a fixed number of input fields based on [otpLength], allowing users to enter
 * numeric or alphanumeric codes one character at a time. This component is typically used in
 * authentication or verification flows.
 *
 * @param otpLength the total number of characters expected for the OTP input. Default is 6
 * @param isError indicates whether the current input is in an error state. When `true`, the OTP
 *   fields will be styled with error indicators (e.g., red border)
 * @param onOtpComplete callback invoked when the user completes entering all characters.
 *   The full OTP string is passed as a parameter
 */
@Composable
fun OtpTextField(
    otpLength: Int = 6,
    isError: Boolean = false,
    errorText: String = "",
    onOtpComplete: (String) -> Unit,
    onDelete: () -> Unit = {}
) {
    var otpValues by remember { mutableStateOf(List(otpLength) { "" }) }
    val focusRequesters = remember(otpLength) { List(otpLength) { FocusRequester() } }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.distance8dp),
        ) {
            otpValues.forEachIndexed { index, value ->
                OutlinedTextField(
                    value = value,
                    onValueChange = {
                        if (it.length <= 1 && it.all { char -> char.isDigit() }) {
                            otpValues = otpValues.toMutableList().also { list -> list[index] = it }

                            if (it.isNotEmpty() && index < otpLength - 1) {
                                focusRequesters[index + 1].requestFocus()
                            }

                            if (otpValues.all { it.length == 1 }) {
                                onOtpComplete(otpValues.joinToString(""))
                            }
                        }
                    },
                    isError = isError,
                    isShowIcon = false,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        textAlign = TextAlign.Center,
                        fontSize = 20.sp
                    ),
                    modifier = Modifier
                        .size(height = MaterialTheme.dimens.distance80dp, width = MaterialTheme.dimens.distance75dp)
                        .focusRequester(focusRequesters[index])
                        .onKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown || event.key == Key.Backspace) {
                                onDelete()
                                if (value.isEmpty() && index > 0) {
                                    otpValues = otpValues
                                        .toMutableList()
                                        .also {
                                            it[index - 1] = ""
                                        }
                                    focusRequesters[index - 1].requestFocus()
                                    true
                                } else {
                                    false
                                }
                            } else {
                                false
                            }
                        },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
        }

        if (isError) {
            Text(
                modifier = Modifier
                    .padding(top = MaterialTheme.dimens.distance30dp),
                style = MaterialTheme.typography.bodyLarge,
                text = errorText,
                color = MaterialTheme.colorScheme.error
            )
        }
    }

    LaunchedEffect(Unit) {
        focusRequesters.first().requestFocus()
    }
}
