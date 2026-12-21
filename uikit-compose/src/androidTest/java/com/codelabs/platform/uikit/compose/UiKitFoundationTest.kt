package com.codelabs.platform.uikit.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.codelabs.platform.uikit.R
import com.codelabs.platform.uikit.compose.theme.CodelabsUiKitTheme
import com.codelabs.platform.uikit.compose.theme.UiKitDefaults
import com.codelabs.platform.uikit.compose.theme.UiKitSpacing
import com.codelabs.platform.uikit.compose.theme.UiKitStatus
import com.codelabs.platform.uikit.compose.theme.UiKitTheme
import com.codelabs.platform.uikit.compose.theme.UiKitTokens
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.compose.ui.atoms.CircularProgressRing
import com.codelabs.platform.uikit.compose.ui.atoms.StatusBadge
import com.codelabs.platform.uikit.compose.ui.atoms.button.PrimaryButton
import com.codelabs.platform.uikit.compose.ui.molecules.ActionTile
import com.codelabs.platform.uikit.compose.ui.molecules.DetailRow
import com.codelabs.platform.uikit.compose.ui.molecules.MetricCard
import com.codelabs.platform.uikit.compose.ui.molecules.SectionHeader
import com.codelabs.platform.uikit.compose.ui.molecules.StatePanel
import com.codelabs.platform.uikit.compose.ui.molecules.checkbox.IndeterminateCheckBox
import com.codelabs.platform.uikit.compose.ui.organisms.tab.ScrollableTabs
import com.codelabs.platform.uikit.compose.ui.templates.dialog.BottomSheet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UiKitFoundationTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun palettesMeetTheFoundationContrastTargets() {
        val defaults = listOf(
            UiKitDefaults.lightColors to UiKitDefaults.lightStatusColors,
            UiKitDefaults.darkColors to UiKitDefaults.darkStatusColors,
        )
        for ((colors, statuses) in defaults) {
            val pairs = listOf(
                colors.background to colors.onBackground,
                colors.surface to colors.onSurface,
                colors.surfaceVariant to colors.onSurfaceVariant,
                colors.primary to colors.onPrimary,
                colors.primaryContainer to colors.onPrimaryContainer,
                colors.secondary to colors.onSecondary,
                colors.secondaryContainer to colors.onSecondaryContainer,
                colors.tertiary to colors.onTertiary,
                colors.tertiaryContainer to colors.onTertiaryContainer,
                colors.errorContainer to colors.onErrorContainer,
                statuses.successContainer to statuses.onSuccessContainer,
                statuses.warningContainer to statuses.onWarningContainer,
            )
            for ((container, foreground) in pairs) {
                assertTrue("$container / $foreground", contrast(container, foreground) >= 4.5)
            }
            assertTrue(contrast(colors.surface, colors.outline) >= 3)
        }
    }

    @Test
    fun changesWindowInsetWhilePreservingTypeAndTouchTarget() {
        val width = mutableStateOf(390)
        compose.setContent {
            val window = object : WindowInfo {
                override val isWindowFocused: Boolean = true
                override val containerSize: IntSize get() = IntSize(width.value, 900)
            }
            CompositionLocalProvider(LocalDensity provides Density(1f, 2f), LocalWindowInfo provides window) {
                CodelabsUiKitTheme {
                    val spacing = UiKitTheme.spacing
                    check(MaterialTheme.dimens.distance48dp == 48.dp)
                    check(spacing.minimumTouchTarget == 48.dp)
                    check(MaterialTheme.typography.bodyLarge.fontSize == 16.sp)
                    check(MaterialTheme.typography.labelSmall.fontSize == 11.sp)
                    Text("Inset ${spacing.screenInset.value.toInt()}")
                }
            }
        }
        compose.onNodeWithText("Inset 16").assertExists()
        compose.runOnIdle { width.value = 900 }
        compose.onNodeWithText("Inset 24").assertExists()
    }

    @Test
    fun appliesHostOverridesAndKeepsTheLabeledCheckboxControlled() {
        check(runCatching { UiKitSpacing(minimumTouchTarget = 33.6.dp) }.exceptionOrNull() is IllegalArgumentException)
        val value = mutableStateOf(ToggleableState.Off)
        val tokens = UiKitTokens(spacing = UiKitSpacing(minimumTouchTarget = 56.dp))
        compose.setContent {
            CodelabsUiKitTheme(tokens) {
                check(UiKitTheme.spacing.minimumTouchTarget == 56.dp)
                IndeterminateCheckBox(
                    state = value.value,
                    label = "Include internet checks",
                    onStateChange = { value.value = it },
                )
            }
        }
        val row = compose.onNodeWithText("Include internet checks")
        row.assertHeightIsEqualTo(56.dp).assertIsOff().performClick().assertIsOn()
        compose.runOnIdle { value.value = ToggleableState.Off }
        row.assertIsOff()
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun bottomSheetKeepsItsTitleAndCloseActionWithoutADragHandle() {
        val open = mutableStateOf(true)
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val close = context.getString(R.string.codelabs_uikit_close)
        compose.setContent {
            CodelabsUiKitTheme {
                if (open.value) {
                    BottomSheet(title = "Device details", showDragHandler = false, onDismissRequest = { open.value = false }) {
                        Text("Gateway")
                    }
                }
            }
        }
        compose.onNodeWithText("Device details").assertExists()
        compose.onNodeWithText("Gateway").assertExists()
        compose.onNodeWithContentDescription(close).performClick()
        compose.runOnIdle { assertEquals(false, open.value) }
    }

    @Test
    fun sharedComponentsRenderNetworkDiagnosticStatesAndActions() {
        val tabs = listOf("DNS", "Subnet", "WHOIS")
        val selected = mutableStateOf(tabs.first())
        val opened = mutableStateOf(false)
        compose.setContent {
            CodelabsUiKitTheme(darkTheme = true) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    SectionHeader("Connection health")
                    StatusBadge("Partial measurement", status = UiKitStatus.Warning)
                    CircularProgressRing(0.75f, Modifier.size(76.dp)) { Text("75%") }
                    MetricCard("HTTPS response", "202 ms")
                    DetailRow("Gateway", "10.0.2.2", monospace = true, selectable = true)
                    ActionTile("Network Doctor", onClick = { opened.value = true })
                    if (opened.value) StatePanel("No cached results")
                    ScrollableTabs(tabs, selected.value, { it }, { selected.value = it }, Modifier.heightIn(min = 50.dp))
                    PrimaryButton(text = "Run again", loadingText = "Checking connection", isLoading = true, onClick = {})
                }
            }
        }
        compose.onNodeWithText("Partial measurement").assertExists()
        compose.onNodeWithText("75%").assertExists()
        compose.onNodeWithText("10.0.2.2").assertExists()
        compose.onNodeWithText("Network Doctor").performClick()
        compose.onNodeWithText("No cached results").assertExists()
        compose.onNodeWithText("Subnet").performClick().assertIsSelected()
        compose.onNodeWithText("Checking connection").assertExists()
    }

    private fun contrast(a: Color, b: Color): Double {
        val first = a.luminance().toDouble()
        val second = b.luminance().toDouble()
        return (maxOf(first, second) + 0.05) / (minOf(first, second) + 0.05)
    }
}
