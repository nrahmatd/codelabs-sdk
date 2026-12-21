package com.codelabs.platform.uikit.compose.typography

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle

@Immutable
data class CaptionTypography(
    val largeBold: TextStyle,
    val largeRegular: TextStyle,
    val mediumBold: TextStyle,
    val mediumRegular: TextStyle
)
