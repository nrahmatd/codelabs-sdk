package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codelabs.platform.uikit.compose.theme.CodelabsUiKitTheme
import com.codelabs.platform.uikit.compose.theme.UiKitTheme
import com.codelabs.platform.uikit.compose.ui.atoms.LoadingIndicator

/** Full-parent loading overlay that blocks pointer input to underlying content. */
@Composable
fun LoadingOverlay(
    modifier: Modifier = Modifier,
    message: String? = null,
    scrimColor: Color = MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
    contentColor: Color = MaterialTheme.colorScheme.onBackground,
    indicatorColor: Color = MaterialTheme.colorScheme.primary,
) {
    val spacing = UiKitTheme.spacing
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(scrimColor)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                        event.changes.forEach { it.consume() }
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = spacing.screenInset),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.itemGap),
        ) {
            LoadingIndicator(
                size = 40.dp,
                color = indicatorColor,
            )
            message?.let {
                Text(
                    text = it,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    color = contentColor,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Preview(name = "LoadingOverlay Light", showBackground = true, widthDp = 360, heightDp = 240)
@Composable
private fun LoadingOverlayLightPreview() {
    CodelabsUiKitTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            LoadingOverlay(message = "Loading content...")
        }
    }
}

@Preview(name = "LoadingOverlay Dark", showBackground = true, widthDp = 360, heightDp = 240)
@Composable
private fun LoadingOverlayDarkPreview() {
    CodelabsUiKitTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            LoadingOverlay(message = "Loading content...")
        }
    }
}
