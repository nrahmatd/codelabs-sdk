package com.codelabs.platform.uikit.compose.typography

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle

@Immutable
data class LinkTypography(
    val large: TextStyle,
    val medium: TextStyle,
    val small: TextStyle,
)
