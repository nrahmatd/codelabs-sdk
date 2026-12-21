package com.codelabs.platform.uikit.compose.uimodel

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

/**
 * Source of the image to render.
 *
 * - [ImageSource.Url]      → remote image (Coil)
 * - [ImageSource.Drawable] → local drawable resource
 * - [ImageSource.Icon]     → local drawable intended to behave as an icon
 */
sealed interface ImageSource {

    data class Url(
        val value: String
    ) : ImageSource

    data class Drawable(
        @param:DrawableRes val resId: Int
    ) : ImageSource

    data class Icon(
        @param:DrawableRes val resId: Int,
        val tint: Color? = null
    ) : ImageSource
}
