package com.codelabs.platform.uikit.compose.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Fixed dp values for consumers of the original dimension API. */
@Immutable
data class Dimens(
    val distance0dp: Dp = 0.dp,
    val distance1dp: Dp = 1.dp,
    val distance1_5dp: Dp = 1.5.dp,
    val distance2dp: Dp = 2.dp,
    val distance3dp: Dp = 3.dp,
    val distance4dp: Dp = 4.dp,
    val distance5dp: Dp = 5.dp,
    val distance6dp: Dp = 6.dp,
    val distance7dp: Dp = 7.dp,
    val distance8dp: Dp = 8.dp,
    val distance9dp: Dp = 9.dp,
    val distance10dp: Dp = 10.dp,
    val distance11dp: Dp = 11.dp,
    val distance12dp: Dp = 12.dp,
    val distance13dp: Dp = 13.dp,
    val distance14dp: Dp = 14.dp,
    val distance15dp: Dp = 15.dp,
    val distance16dp: Dp = 16.dp,
    val distance17dp: Dp = 17.dp,
    val distance18dp: Dp = 18.dp,
    val distance19dp: Dp = 19.dp,
    val distance20dp: Dp = 20.dp,
    val distance22dp: Dp = 22.dp,
    val distance24dp: Dp = 24.dp,
    val distance25dp: Dp = 25.dp,
    val distance27dp: Dp = 27.dp,
    val distance28dp: Dp = 28.dp,
    val distance30dp: Dp = 30.dp,
    val distance32dp: Dp = 32.dp,
    val distance35dp: Dp = 35.dp,
    val distance36dp: Dp = 36.dp,
    val distance37dp: Dp = 37.dp,
    val distance38dp: Dp = 38.dp,
    val distance40dp: Dp = 40.dp,
    val distance42dp: Dp = 42.dp,
    val distance44dp: Dp = 44.dp,
    val distance45dp: Dp = 45.dp,
    val distance47dp: Dp = 47.dp,
    val distance48dp: Dp = 48.dp,
    val distance50dp: Dp = 50.dp,
    val distance52dp: Dp = 52.dp,
    val distance56dp: Dp = 56.dp,
    val distance57dp: Dp = 57.dp,
    val distance60dp: Dp = 60.dp,
    val distance64dp: Dp = 64.dp,
    val distance65dp: Dp = 65.dp,
    val distance70dp: Dp = 70.dp,
    val distance72dp: Dp = 72.dp,
    val distance75dp: Dp = 75.dp,
    val distance80dp: Dp = 80.dp,
    val distance86dp: Dp = 86.dp,
    val distance90dp: Dp = 90.dp,
    val distance98dp: Dp = 98.dp,
    val distance100dp: Dp = 100.dp,
    val distance105dp: Dp = 105.dp,
    val distance108dp: Dp = 108.dp,
    val distance120dp: Dp = 120.dp,
    val distance140dp: Dp = 140.dp,
    val distance144dp: Dp = 144.dp,
    val distance150dp: Dp = 150.dp,
    val distance160dp: Dp = 160.dp,
    val distance168dp: Dp = 168.dp,
    val distance170dp: Dp = 170.dp,
    val distance180dp: Dp = 180.dp,
    val distance190dp: Dp = 190.dp,
    val distance200dp: Dp = 200.dp,
    val distance202dp: Dp = 202.dp,
    val distance220dp: Dp = 220.dp,
    val distance228dp: Dp = 228.dp,
    val distance250dp: Dp = 250.dp,
    val distance270dp: Dp = 270.dp,
    val distance300dp: Dp = 300.dp,
    val distance310dp: Dp = 310.dp,
    val distance360dp: Dp = 360.dp,
    val distance368dp: Dp = 368.dp,
    val distance380dp: Dp = 380.dp,
    val distance650dp: Dp = 650.dp,
)

val MediumDimens = Dimens()

@Deprecated("Use fixed dimensions or UiKitTheme.spacing for responsive layout.")
val CompactDimens = MediumDimens

@Deprecated("Use fixed dimensions or UiKitTheme.spacing for responsive layout.")
val TabletDimens = MediumDimens

@Composable
fun DimenUtils(
    appDimens: Dimens,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalAppDimens provides appDimens, content = content)
}

val LocalAppDimens = staticCompositionLocalOf { MediumDimens }
