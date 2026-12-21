package com.codelabs.platform.uikit.compose.uimodel

import androidx.compose.ui.graphics.Color

data class InfoBadgeUi(
    val backgroundColor: Color,
    val icon: ImageSource? = null,
    val text: TextUi,
    val textColor: Color,
)
