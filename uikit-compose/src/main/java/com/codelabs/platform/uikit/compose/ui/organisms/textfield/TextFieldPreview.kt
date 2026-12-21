package com.codelabs.platform.uikit.compose.ui.organisms.textfield

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.compose.theme.Red500
import com.codelabs.platform.uikit.compose.theme.dimens

@Preview
@Composable
internal fun TextFieldPreview() {
    var text by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }

    TextField(
        value = text,
        onValueChange = {
            text = it
        },
        placeholder = "0",
        isShowIcon = false,
    )
}

@Preview
@Composable
internal fun SearchTextFieldPreview() {
    var text by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue())
    }

    TextField(
        value = text,
        onValueChange = {
            text = it
        },
        placeholder = "Cari snack nabati",
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = MaterialTheme.colorScheme.outlineVariant,
            disabledContainerColor = MaterialTheme.colorScheme.onSurfaceVariant,
            errorContainerColor = Red500,
            cursorColor = MaterialTheme.colorScheme.primary,
            errorCursorColor = Red500,
            focusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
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
