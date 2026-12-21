package com.codelabs.platform.uikit.compose.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import com.codelabs.platform.uikit.compose.typography.CustomTypography
import com.codelabs.platform.uikit.compose.typography.LocalUiKitTypography

/** Applies default Codelabs tokens, with compatibility overrides for dimensions and typography. */
@Composable
fun CodelabsUiKitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    colorScheme: ColorScheme? = null,
    typography: CustomTypography? = null,
    dimensions: Dimens? = null,
    content: @Composable () -> Unit,
) {
    ProvideUiKitTheme(
        tokens = UiKitTokens(
            colorScheme = colorScheme,
            typography = typography?.material ?: UiKitDefaults.typography,
        ),
        darkTheme = darkTheme,
        dynamicColor = dynamicColor,
        dimensions = dimensions ?: MediumDimens,
        customTypography = typography,
        content = content,
    )
}

/** Applies Material 3 roles and the shared spacing and status tokens. */
@Composable
fun CodelabsUiKitTheme(
    tokens: UiKitTokens,
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    ProvideUiKitTheme(
        tokens = tokens,
        darkTheme = darkTheme,
        dynamicColor = dynamicColor,
        dimensions = MediumDimens,
        customTypography = null,
        content = content,
    )
}

@Composable
private fun ProvideUiKitTheme(
    tokens: UiKitTokens,
    darkTheme: Boolean,
    dynamicColor: Boolean,
    dimensions: Dimens,
    customTypography: CustomTypography?,
    content: @Composable () -> Unit,
) {
    val colors = tokens.colorScheme ?: when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> UiKitDefaults.darkColors
        else -> UiKitDefaults.lightColors
    }
    val spacing = tokens.spacing ?: run {
        val widthPx = LocalWindowInfo.current.containerSize.width
        val width = with(LocalDensity.current) { widthPx.toDp() }
        if (width < 600.dp) UiKitDefaults.compactSpacing else UiKitDefaults.widerSpacing
    }
    val status = tokens.statusColors ?: if (darkTheme) DarkStatusColors else LightStatusColors
    val legacyTypography = customTypography ?: remember(tokens.typography) {
        CustomTypography.fromMaterial(tokens.typography)
    }

    CompositionLocalProvider(
        LocalAppDimens provides dimensions,
        LocalUiKitSpacing provides spacing,
        LocalUiKitStatusColors provides status,
        LocalUiKitTypography provides legacyTypography,
        LocalMinimumInteractiveComponentSize provides spacing.minimumTouchTarget,
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = tokens.typography,
            shapes = tokens.shapes,
            content = content,
        )
    }
}

val MaterialTheme.dimens: Dimens
    @Composable
    @ReadOnlyComposable
    get() = LocalAppDimens.current
