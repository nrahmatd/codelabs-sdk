package com.codelabs.platform.uikit.compose.typography

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle

@Immutable
data class HeadingTypography(
    val extraLarge: TextStyle,
    val large: TextStyle,
    val h1Bold: TextStyle,
    val h1Regular: TextStyle,
    val h2Bold: TextStyle,
    val h2Regular: TextStyle,
    val h3Bold: TextStyle,
    val h3Regular: TextStyle,
)
