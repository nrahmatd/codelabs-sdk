package com.codelabs.platform.uikit.compose.uimodel

data class TextUi(
    val resId: Int,
    val args: List<Any> = emptyList(),
    val count: Int? = null
) {
    companion object {
        val Empty = TextUi(resId = 0)
    }
}
