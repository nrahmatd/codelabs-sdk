package com.codelabs.platform.uikit.compose.typography

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

internal val CodelabsTypography = Typography(
    headlineMedium = textStyle(24, 30, FontWeight.SemiBold),
    headlineSmall = textStyle(24, 30, FontWeight.SemiBold),
    titleLarge = textStyle(20, 26, FontWeight.SemiBold),
    titleMedium = textStyle(16, 22, FontWeight.SemiBold),
    titleSmall = textStyle(14, 20, FontWeight.SemiBold),
    bodyLarge = textStyle(16, 24),
    bodyMedium = textStyle(14, 20),
    bodySmall = textStyle(12, 16),
    labelLarge = textStyle(14, 20, FontWeight.Medium),
    labelMedium = textStyle(12, 16, FontWeight.Medium),
    labelSmall = textStyle(11, 16, FontWeight.Medium),
)

private fun textStyle(size: Int, lineHeight: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(
        fontFamily = uiKitFontFamily,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        fontWeight = weight,
    )

@Deprecated("Use UiKitDefaults.typography or MaterialTheme.typography.")
val CompactTypography = CodelabsTypography

@Deprecated("Use UiKitDefaults.typography or MaterialTheme.typography.")
val MediumTypography = CodelabsTypography

@Deprecated("Use UiKitDefaults.typography or MaterialTheme.typography.")
val TabletTypography = CodelabsTypography
