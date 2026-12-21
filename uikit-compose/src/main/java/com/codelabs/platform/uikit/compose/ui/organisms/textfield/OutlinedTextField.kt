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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.codelabs.platform.uikit.R
import com.codelabs.platform.uikit.compose.theme.dimens

/**
 * OutlinedTextFieldComponent is a customizable Composable for displaying a Material-style
 * outlined text field. This version accepts a [TextFieldValue] as input, supporting advanced
 * editing features such as cursor placement and selection. It is suitable for forms or other
 * input scenarios requiring a visually distinct, outlined field.
 *
 * @param value the input [TextFieldValue] to be displayed in the text field
 * @param onValueChange the callback triggered whenever the text input changes. The updated
 *   [TextFieldValue] is passed as a parameter
 * @param placeholder optional placeholder text displayed when the input field is empty and
 *   not focused
 * @param modifier the [Modifier] applied to the text field layout
 * @param enabled whether the text field is enabled for user interaction. When `false`, the field
 *   is visually and functionally disabled
 * @param readOnly if `true`, the field is not editable but can still be focused and copied from
 * @param textStyle the [TextStyle] applied to the text input. Defaults to
 *   [MaterialTheme.typography.bodyMedium]
 * @param labelTextStyle the [TextStyle] used for the label text. Defaults to
 *   [MaterialTheme.typography.bodyMedium]
 * @param labelTextColor the color of the label text. Defaults to [MaterialTheme.colorScheme.onSurfaceVariant]
 * @param isError indicates whether the field is in an error state. When `true`, visual error
 *   indicators like border and cursor are shown
 * @param errorText optional text shown below the field when [isError] is `true`
 * @param labelText optional label displayed inside the text field container
 * @param isPasswordType when `true`, the input is visually transformed (e.g., hidden) for password entry
 * @param isShowIcon determines whether a password visibility toggle icon is shown if
 *   [isPasswordType] is true
 * @param leadingIcon optional Composable displayed at the start of the text field
 * @param trailingIcon optional Composable displayed at the end of the text field
 * @param keyboardOptions defines keyboard behavior including [KeyboardType] and [ImeAction]
 * @param keyboardActions callback actions invoked when an IME action is triggered
 * @param singleLine if `true`, makes the field a single horizontal line. Overrides [maxLines]
 * @param maxLines maximum number of visible lines allowed. Ignored if [singleLine] is `true`
 * @param minLines minimum number of visible lines. Must satisfy 1 <= [minLines] <= [maxLines]
 * @param shape defines the shape of the field’s border. Default is a rounded rectangle using
 *   [MaterialTheme.dimens.distance12dp]
 * @param colors [TextFieldColors] used to resolve colors for different field states such as
 *   focused, unfocused, error, and disabled. Defaults to [OutlinedTextFieldDefaults.colors]
 */
@Composable
fun OutlinedTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    outerModifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    labelTextStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    labelTextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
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
    colors: TextFieldColors = defaultOutlinedTextFieldColor()
) {

    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = outerModifier
    ) {
        if (labelText.isNotEmpty()) {
            Text(
                style = labelTextStyle,
                color = labelTextColor,
                text = labelText
            )
            Spacer(modifier = Modifier.size(size = MaterialTheme.dimens.distance4dp))
        }
        OutlinedTextField(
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
            supportingText = if (isError && errorText.isNotBlank()) {
                {
                    Text(
                        style = MaterialTheme.typography.bodyMedium,
                        text = errorText,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            } else null,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            colors = colors,
            keyboardOptions = if (isPasswordType) keyboardOptions.copy(keyboardType = KeyboardType.Password) else keyboardOptions,
            keyboardActions = keyboardActions,
            shape = shape,
        )
    }
}

/**
 * OutlinedTextFieldComponent is a customizable Composable for displaying a Material-style
 * outlined text field. This version accepts a plain [String] input, making it suitable for
 * simpler text inputs where cursor position and selection state are not needed. It supports
 * password input, icons, validation states, and keyboard behaviors.
 *
 * @param value the current text input as a [String] to be displayed in the text field
 * @param onValueChange the callback triggered whenever the input text changes.
 *   The updated [String] value is passed as a parameter
 * @param placeholder optional placeholder text shown when the field is empty
 * @param modifier the [Modifier] applied to the text field
 * @param enabled determines whether the text field is enabled for interaction. If `false`, the
 *   field is visually and functionally disabled
 * @param readOnly if `true`, the field cannot be edited but can still be focused and copied from
 * @param textStyle the [TextStyle] applied to the input text. Defaults to
 *   [MaterialTheme.typography.bodyMedium]
 * @param labelTextStyle the [TextStyle] applied to the label text. Defaults to
 *   [MaterialTheme.typography.bodyMedium]
 * @param labelTextColor the color of the label text. Defaults to [MaterialTheme.colorScheme.onSurfaceVariant]
 * @param isError indicates if the input is in an error state. When `true`, error styling is applied
 *   (e.g., red border and cursor)
 * @param errorText optional text to display below the field when [isError] is `true`
 * @param labelText optional label text shown inside the text field container
 * @param leadingIcon optional Composable shown at the start of the text field
 * @param trailingIcon optional Composable shown at the end of the text field
 * @param isPasswordType if `true`, the input will be visually transformed for password entry
 * @param isShowIcon if `true`, displays a trailing icon to toggle password visibility when
 *   [isPasswordType] is enabled
 * @param keyboardOptions defines the keyboard appearance and behavior such as [KeyboardType]
 *   and [ImeAction]
 * @param keyboardActions callbacks triggered when keyboard IME actions occur
 * @param singleLine when `true`, the field is rendered as a single horizontal line. Overrides [maxLines]
 * @param maxLines the maximum number of visible lines. Ignored if [singleLine] is `true`
 * @param minLines the minimum number of visible lines to display
 * @param shape defines the shape of the outlined border. Default is a rounded rectangle using
 *   [MaterialTheme.dimens.distance12dp]
 * @param colors [TextFieldColors] instance used to define the color styling for various states
 *   such as focused, unfocused, error, etc. Defaults to [OutlinedTextFieldDefaults.colors]
 */
@Composable
fun OutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    outerModifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    labelTextStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    labelTextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    isError: Boolean = false,
    errorText: String = "",
    labelText: String = "",
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    isPasswordType: Boolean = false,
    isShowIcon: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    shape: Shape = MaterialTheme.shapes.medium,
    colors: TextFieldColors = defaultOutlinedTextFieldColor()
) {

    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = outerModifier
    ) {
        if (labelText.isNotEmpty()) {
            Text(
                style = labelTextStyle,
                color = labelTextColor,
                text = labelText
            )
            Spacer(modifier = Modifier.size(size = MaterialTheme.dimens.distance4dp))
        }
        OutlinedTextField(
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
            supportingText = if (isError && errorText.isNotBlank()) {
                {
                    Text(
                        style = MaterialTheme.typography.bodyMedium,
                        text = errorText,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            } else null,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            colors = colors,
            keyboardOptions = if (isPasswordType) keyboardOptions.copy(keyboardType = KeyboardType.Password) else keyboardOptions,
            keyboardActions = keyboardActions,
            shape = shape,
        )
    }
}

@Composable
private fun defaultOutlinedTextFieldColor() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    errorBorderColor = MaterialTheme.colorScheme.error,
    cursorColor = MaterialTheme.colorScheme.primary,
    disabledTextColor = MaterialTheme.colorScheme.onSurface,
    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    disabledBorderColor = MaterialTheme.colorScheme.outlineVariant,
)
