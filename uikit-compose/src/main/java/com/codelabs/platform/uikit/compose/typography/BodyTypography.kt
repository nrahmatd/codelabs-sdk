package com.codelabs.platform.uikit.compose.typography

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle

@Immutable
data class BodyTypography(
    val largeBold: TextStyle,
    val largeMedium: TextStyle,
    val largeRegular: TextStyle,
    val largeItalic: TextStyle,
    val mediumBold: TextStyle,
    val mediumRegular: TextStyle,
    val mediumItalic: TextStyle,
)
