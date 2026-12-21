package com.codelabs.platform.uikit.compose.ui.organisms.textfield

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.compose.theme.dimens

@Preview
@Composable
internal fun EmailTextFieldPreview() {
    var text by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }

    OutlinedTextField(
        value = text,
        onValueChange = {
            text = it
        },
        modifier = Modifier.fillMaxWidth(),
        placeholder = "Ex: name@example.com",
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        labelText = "Email"
    )
}

@Preview
@Composable
internal fun PasswordTextFieldPreview() {
    var text by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }

    OutlinedTextField(
        value = text,
        onValueChange = {
            text = it
        },
        modifier = Modifier.fillMaxWidth(),
        placeholder = "Ex: Example1234",
        isPasswordType = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        labelText = "Password"
    )
}

@Preview
@Composable
internal fun ErrorTextFieldPreview() {
    var text by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }

    OutlinedTextField(
        value = text,
        onValueChange = {
            text = it
        },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        labelText = "Error Textfield",
        isError = true,
        errorText = "Error Textfield"
    )
}

@Preview
@Composable
internal fun OtpTextFieldPreview() {
    var isError by remember { mutableStateOf(false) }

    OtpTextField(
        onOtpComplete = { otp ->
            isError = otp == "123456"
        },
        onDelete = {
            isError = false
        },
        isError = isError
    )
}

@Preview
@Composable
internal fun SearchOutlinedTextFieldPreview() {
    var text by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }

    OutlinedTextField(
        value = text,
        onValueChange = {
            text = it
        },
        placeholder = "Cari snack nabati",
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        shape = RoundedCornerShape(MaterialTheme.dimens.distance36dp)
    )
}
