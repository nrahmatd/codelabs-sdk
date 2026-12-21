package com.codelabs.platform.uikit.compose.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.codelabs.platform.uikit.compose.typography.CodelabsTypography

@Immutable
data class UiKitSpacing(
    val screenInset: Dp = 16.dp,
    val cardPadding: Dp = 16.dp,
    val sectionGap: Dp = 24.dp,
    val itemGap: Dp = 12.dp,
    val inlineGap: Dp = 8.dp,
    val compactGap: Dp = 4.dp,
    val minimumTouchTarget: Dp = 48.dp,
) {
    init {
        require(minimumTouchTarget.value.isFinite() && minimumTouchTarget >= 48.dp) {
            "Interactive targets must be at least 48 dp."
        }
    }
}

@Immutable
data class UiKitStatusColors(
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
)

/** Optional host overrides. Unset colors and spacing use the active theme and window defaults. */
@Immutable
data class UiKitTokens(
    val colorScheme: ColorScheme? = null,
    val typography: Typography = UiKitDefaults.typography,
    val shapes: Shapes = UiKitDefaults.shapes,
    val spacing: UiKitSpacing? = null,
    val statusColors: UiKitStatusColors? = null,
)

object UiKitDefaults {
    val typography: Typography = CodelabsTypography
    val shapes: Shapes = Shapes(
        extraSmall = RoundedCornerShape(4.dp),
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(12.dp),
        large = RoundedCornerShape(16.dp),
        extraLarge = RoundedCornerShape(24.dp),
    )

    val lightColors: ColorScheme get() = LightColors
    val darkColors: ColorScheme get() = DarkColors
    val lightStatusColors: UiKitStatusColors get() = LightStatusColors
    val darkStatusColors: UiKitStatusColors get() = DarkStatusColors

    internal val compactSpacing = UiKitSpacing()
    internal val widerSpacing = UiKitSpacing(screenInset = 24.dp)
}

internal val LocalUiKitSpacing = staticCompositionLocalOf { UiKitDefaults.compactSpacing }
internal val LocalUiKitStatusColors = staticCompositionLocalOf<UiKitStatusColors?> { null }

/** Extension tokens kept alongside the Material 3 color, typography and shape systems. */
object UiKitTheme {
    val spacing: UiKitSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalUiKitSpacing.current

    val statusColors: UiKitStatusColors
        @Composable
        @ReadOnlyComposable
        get() = LocalUiKitStatusColors.current
            ?: if (MaterialTheme.colorScheme.surface.luminance() < 0.45f) {
                DarkStatusColors
            } else {
                LightStatusColors
            }
}
