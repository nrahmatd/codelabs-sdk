package com.codelabs.platform.uikit.compose.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

enum class UiKitStatus {
    Neutral, Info, Success, Warning, Error,
}

@Immutable
data class UiKitContentColors(val container: Color, val content: Color)

val UiKitStatus.colors: UiKitContentColors
    @Composable
    @ReadOnlyComposable
    get() {
        val material = MaterialTheme.colorScheme
        val status = UiKitTheme.statusColors
        return when (this) {
            UiKitStatus.Neutral -> UiKitContentColors(material.surfaceVariant, material.onSurfaceVariant)
            UiKitStatus.Info -> UiKitContentColors(material.primaryContainer, material.onPrimaryContainer)
            UiKitStatus.Success -> UiKitContentColors(status.successContainer, status.onSuccessContainer)
            UiKitStatus.Warning -> UiKitContentColors(status.warningContainer, status.onWarningContainer)
            UiKitStatus.Error -> UiKitContentColors(material.errorContainer, material.onErrorContainer)
        }
    }
