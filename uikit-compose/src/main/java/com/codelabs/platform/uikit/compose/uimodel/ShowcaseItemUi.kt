package com.codelabs.platform.uikit.compose.uimodel

data class ShowcaseItemUi(
    val image: ImageSource,
    val code: String,
    val title: String,
    val price: String,
    val badge: InfoBadgeUi? = null
)
