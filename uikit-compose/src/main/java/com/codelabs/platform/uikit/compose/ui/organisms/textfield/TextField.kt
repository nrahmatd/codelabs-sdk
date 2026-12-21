package com.codelabs.platform.uikit.compose.ui.organisms.textfield

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.codelabs.platform.uikit.R
import com.codelabs.platform.uikit.compose.theme.dimens

/**
 * TextFieldComponent is a customizable Composable wrapper for a Material-style text field.
 * It allows input of [TextFieldValue], with options for styling, error indication, icons, password
 * visibility, and other behavior commonly required in form fields or input interfaces.
 *
 * @param value the input [TextFieldValue] to be shown in the text field
 * @param onValueChange the callback triggered when the input service updates values in
 *   [TextFieldValue]. An updated [TextFieldValue] is provided as a parameter to the callback
 * @param placeholder the optional placeholder to be displayed when the input text is empty
 * @param modifier the [Modifier] to be applied to this text field
 * @param enabled controls the enabled state of this text field. When `false`, the text field will
 *   not respond to user input, and it appears visually disabled and is hidden from accessibility
 *   services
 * @param readOnly controls the editable state of the text field. When `true`, the user cannot
 *   modify the content, but can still focus and copy from it
 * @param textStyle the [TextStyle] applied to the input text. Defaults to [MaterialTheme.typography.bodyMedium]
 * @param labelTextStyle the [TextStyle] applied to the label text. Defaults to [MaterialTheme.typography.titleMedium]
 * @param isError indicates if the current value is in an error state. If true, the text field's
 *   border, label, and cursor will be displayed in error color
 * @param errorText optional supporting text to be shown below the field when in an error state
 * @param labelText optional label to be displayed inside the text field container
 * @param isPasswordType when `true`, the field masks the input and optionally supports toggling
 *   password visibility
 * @param isShowIcon determines whether the visibility toggle icon is shown when [isPasswordType] is true
 * @param leadingIcon optional Composable to be displayed at the start of the text field
 * @param trailingIcon optional Composable to be displayed at the end of the text field
 * @param keyboardOptions software keyboard options like [KeyboardType] and [ImeAction]
 * @param keyboardActions callback actions triggered from the keyboard (IME) actions
 * @param singleLine when `true`, makes the text field a single horizontally scrollable line
 *   regardless of input. This overrides [maxLines]
 * @param maxLines maximum number of visible lines the text field can expand to. Ignored when
 *   [singleLine] is true
 * @param minLines minimum number of visible lines for the text field
 * @param shape defines the shape of the container. Defaults to a rounded shape using
 *   [MaterialTheme.dimens.distance12dp]
 * @param colors [TextFieldColors] instance used to resolve colors in various states like focused,
 *   unfocused, disabled, and error
 */
@Composable
fun TextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    outerModifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    labelTextStyle: TextStyle = MaterialTheme.typography.titleMedium,
    isError: Boolean = false,
    errorText: String = "",
    labelText: String = "",
    isPasswordType: Boolean = false,
    isShowIcon: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    shape: Shape = MaterialTheme.shapes.medium,
    colors: TextFieldColors = TextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.outlineVariant,
        disabledContainerColor = MaterialTheme.colorScheme.onSurfaceVariant,
        errorContainerColor = MaterialTheme.colorScheme.errorContainer,
        cursorColor = MaterialTheme.colorScheme.primary,
        errorCursorColor = MaterialTheme.colorScheme.error,
        focusedIndicatorColor = MaterialTheme.colorScheme.primary
    ),
) {

    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = outerModifier
    ) {
        if (labelText.isNotEmpty()) {
            Text(
                style = labelTextStyle,
                text = labelText
            )
            Spacer(modifier = Modifier.size(size = MaterialTheme.dimens.distance4dp))
        }
        TextField(
            value = value,
            onValueChange = {
                onValueChange(it)
            },
            modifier = modifier,
            enabled = enabled,
            readOnly = readOnly,
            textStyle = textStyle,
            placeholder = {
                Text(
                    style = MaterialTheme.typography.bodyMedium,
                    text = placeholder,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            isError = isError,
            visualTransformation =
                if (!isPasswordType || passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
            leadingIcon = if (!isShowIcon) null else {
                leadingIcon
            },
            trailingIcon = if (!isShowIcon) null else {
                when {
                    trailingIcon != null -> trailingIcon
                    else -> {
                        {
                            if (isPasswordType && !isError) {
                                val icon =
                                    if (passwordVisible) R.drawable.codelabs_uikit_ic_visibility_off
                                    else R.drawable.codelabs_uikit_ic_visibility
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        painter = painterResource(id = icon),
                                        contentDescription = stringResource(
                                            if (passwordVisible) R.string.codelabs_uikit_hide_password
                                            else R.string.codelabs_uikit_show_password,
                                        ),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (isError) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            },
            supportingText = if (!isShowIcon) null else {
                {
                    if (isError) {
                        Text(
                            style = MaterialTheme.typography.bodyMedium,
                            text = errorText,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            keyboardOptions = if (isPasswordType) keyboardOptions.copy(keyboardType = KeyboardType.Password) else keyboardOptions,
            keyboardActions = keyboardActions,
            shape = shape,
            colors = colors,
        )
    }
}

/**
 * TextFieldComponent is a customizable Composable wrapper for a Material-style text field.
 * This version accepts a plain [String] value, making it simpler for common use cases where
 * cursor or selection state is not needed. It supports styling, icons, error display, password
 * visibility toggling, and other behaviors required in form fields.
 *
 * @param value the input text as a [String] to be shown in the text field
 * @param onValueChange the callback triggered when the text input changes. The new [String] value
 *   is passed as a parameter
 * @param placeholder the optional placeholder text displayed when the field is empty
 * @param modifier the [Modifier] to be applied to this text field
 * @param enabled controls whether the text field is enabled for input. When `false`, it appears
 *   disabled and does not accept user interaction
 * @param readOnly controls whether the text field is editable. When `true`, the user can still
 *   focus and copy the content but cannot modify it
 * @param textStyle the [TextStyle] applied to the input text. Defaults to [MaterialTheme.typography.bodyMedium]
 * @param labelTextStyle the [TextStyle] applied to the label text. Defaults to [MaterialTheme.typography.titleMedium]
 * @param isError indicates if the current input is in an error state. If `true`, the text field’s
 *   border, label, and cursor will use error colors
 * @param errorText optional supporting text to be displayed below the field when an error state
 *   is active
 * @param labelText optional label to be displayed inside the text field container
 * @param isPasswordType when `true`, the input will be visually obscured to behave like a password field.
 *   Optionally includes a toggle to show/hide password content
 * @param isShowIcon whether to show the trailing visibility icon for password toggle when [isPasswordType] is true
 * @param leadingIcon optional Composable displayed at the start of the text field
 * @param trailingIcon optional Composable displayed at the end of the text field
 * @param keyboardOptions defines keyboard configuration such as [KeyboardType] and [ImeAction]
 * @param keyboardActions callback actions invoked in response to keyboard (IME) events
 * @param singleLine when `true`, the text field behaves as a single horizontally scrollable line.
 *   Overrides [maxLines]
 * @param maxLines the maximum number of lines the text field can display. Ignored if [singleLine] is `true`
 * @param minLines the minimum number of lines the text field will occupy
 * @param shape defines the shape of the text field’s container. Default is a rounded rectangle
 *   using [MaterialTheme.dimens.distance12dp]
 * @param colors [TextFieldColors] instance to define the visual styling of the text field in different states
 */
@Composable
fun TextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    outerModifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    labelTextStyle: TextStyle = MaterialTheme.typography.titleMedium,
    isError: Boolean = false,
    errorText: String = "",
    labelText: String = "",
    isPasswordType: Boolean = false,
    isShowIcon: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    shape: Shape = MaterialTheme.shapes.medium,
    colors: TextFieldColors = TextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.outlineVariant,
        disabledContainerColor = MaterialTheme.colorScheme.onSurfaceVariant,
        errorContainerColor = MaterialTheme.colorScheme.errorContainer,
        cursorColor = MaterialTheme.colorScheme.primary,
        errorCursorColor = MaterialTheme.colorScheme.error,
        focusedIndicatorColor = MaterialTheme.colorScheme.primary
    ),
) {

    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = outerModifier
    ) {
        if (labelText.isNotEmpty()) {
            Text(
                style = labelTextStyle,
                text = labelText
            )
            Spacer(modifier = Modifier.size(size = MaterialTheme.dimens.distance4dp))
        }
        TextField(
            value = value,
            onValueChange = {
                onValueChange(it)
            },
            modifier = modifier,
            enabled = enabled,
            readOnly = readOnly,
            textStyle = textStyle,
            placeholder = {
                Text(
                    style = MaterialTheme.typography.bodyMedium,
                    text = placeholder,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            isError = isError,
            visualTransformation =
                if (!isPasswordType || passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
            leadingIcon = if (!isShowIcon) null else {
                leadingIcon
            },
            trailingIcon = if (!isShowIcon) null else {
                when {
                    trailingIcon != null -> trailingIcon
                    else -> {
                        {
                            if (isPasswordType && !isError) {
                                val icon =
                                    if (passwordVisible) R.drawable.codelabs_uikit_ic_visibility_off
                                    else R.drawable.codelabs_uikit_ic_visibility
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        painter = painterResource(id = icon),
                                        contentDescription = stringResource(
                                            if (passwordVisible) R.string.codelabs_uikit_hide_password
                                            else R.string.codelabs_uikit_show_password,
                                        ),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (isError) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            },
            supportingText = if (!isShowIcon) null else {
                {
                    if (isError) {
                        Text(
                            style = MaterialTheme.typography.bodyMedium,
                            text = errorText,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            keyboardOptions = if (isPasswordType) keyboardOptions.copy(keyboardType = KeyboardType.Password) else keyboardOptions,
            keyboardActions = keyboardActions,
            shape = shape,
            colors = colors,
        )
    }
}
