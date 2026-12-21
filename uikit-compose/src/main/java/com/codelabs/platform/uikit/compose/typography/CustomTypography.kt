package com.codelabs.platform.uikit.compose.typography

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration

@Immutable
data class CustomTypography(
    val material: Typography,
    val heading: HeadingTypography,
    val body: BodyTypography,
    val caption: CaptionTypography,
    val button: ButtonTypography,
    val link: LinkTypography
) {
    companion object {
        fun fromMaterial(typography: Typography): CustomTypography = with(typography) {
            CustomTypography(
                material = this,
                heading = HeadingTypography(
                    extraLarge = displayLarge,
                    large = displayMedium,
                    h1Bold = headlineMedium.copy(fontWeight = FontWeight.Bold),
                    h1Regular = headlineMedium.copy(fontWeight = FontWeight.Normal),
                    h2Bold = titleLarge.copy(fontWeight = FontWeight.Bold),
                    h2Regular = titleLarge.copy(fontWeight = FontWeight.Normal),
                    h3Bold = titleMedium.copy(fontWeight = FontWeight.Bold),
                    h3Regular = titleMedium.copy(fontWeight = FontWeight.Normal),
                ),
                body = BodyTypography(
                    largeBold = bodyLarge.copy(fontWeight = FontWeight.Bold),
                    largeMedium = bodyLarge.copy(fontWeight = FontWeight.Medium),
                    largeRegular = bodyLarge,
                    largeItalic = bodyLarge.copy(fontStyle = FontStyle.Italic),
                    mediumBold = bodyMedium.copy(fontWeight = FontWeight.Bold),
                    mediumRegular = bodyMedium,
                    mediumItalic = bodyMedium.copy(fontStyle = FontStyle.Italic),
                ),
                caption = CaptionTypography(
                    largeBold = labelMedium.copy(fontWeight = FontWeight.Bold),
                    largeRegular = bodySmall,
                    mediumBold = labelSmall.copy(fontWeight = FontWeight.Bold),
                    mediumRegular = labelSmall,
                ),
                button = ButtonTypography(labelLarge, labelMedium, labelSmall),
                link = LinkTypography(
                    large = bodyLarge.copy(textDecoration = TextDecoration.Underline),
                    medium = bodyMedium.copy(textDecoration = TextDecoration.Underline),
                    small = bodySmall.copy(textDecoration = TextDecoration.Underline),
                ),
            )
        }
    }
}

internal val DefaultUiKitTypography = CustomTypography.fromMaterial(CodelabsTypography)

val LocalUiKitTypography = staticCompositionLocalOf { DefaultUiKitTypography }
