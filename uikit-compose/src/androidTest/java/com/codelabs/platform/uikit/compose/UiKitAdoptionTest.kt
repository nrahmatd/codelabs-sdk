package com.codelabs.platform.uikit.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.codelabs.platform.uikit.compose.theme.CodelabsUiKitTheme
import com.codelabs.platform.uikit.compose.ui.atoms.LinearLoadingBar
import com.codelabs.platform.uikit.compose.ui.molecules.SegmentedChoiceRow
import com.codelabs.platform.uikit.compose.ui.molecules.SelectableListItem
import com.codelabs.platform.uikit.compose.ui.molecules.ToggleChip
import com.codelabs.platform.uikit.compose.ui.organisms.CenteredHeaderBar
import com.codelabs.platform.uikit.compose.ui.organisms.PlaceholderSearchField
import com.codelabs.platform.uikit.compose.ui.templates.dialog.ContentDialog
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UiKitAdoptionTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun centeredHeaderBarShowsBackOnlyWithAHandlerAndUsesHostDescription() {
        var backs = 0
        val canGoBack = mutableStateOf(false)
        compose.setContent {
            CodelabsUiKitTheme {
                CenteredHeaderBar(
                    title = "Details",
                    onNavigateBack = if (canGoBack.value) ({ backs++ }) else null,
                    navigationContentDescription = "Go up",
                )
            }
        }
        compose.onNodeWithText("Details").assertIsDisplayed()
        compose.onNodeWithContentDescription("Go up").assertDoesNotExist()
        compose.runOnIdle { canGoBack.value = true }
        compose.onNodeWithContentDescription("Go up").performClick()
        compose.runOnIdle { assertEquals(1, backs) }
    }

    @Test
    fun placeholderSearchFieldIsControlledAndReportsSearchAndClear() {
        val query = mutableStateOf("")
        var searches = 0
        compose.setContent {
            CodelabsUiKitTheme {
                PlaceholderSearchField(
                    query = query.value,
                    onQueryChange = { query.value = it },
                    placeholder = "Find a title",
                    onSearch = { searches++ },
                    clearContentDescription = "Reset",
                )
            }
        }
        compose.onNodeWithContentDescription("Reset").assertDoesNotExist()
        compose.onNodeWithText("Find a title").performTextInput("abc")
        compose.runOnIdle { assertEquals("abc", query.value) }
        compose.onNodeWithText("abc").performImeAction()
        compose.runOnIdle { assertEquals(1, searches) }
        compose.onNodeWithContentDescription("Reset").performClick()
        compose.runOnIdle { assertEquals("", query.value) }
        compose.onNodeWithText("Find a title").assertExists()
    }

    @Test
    fun toggleChipStaysCallerControlled() {
        val selected = mutableStateOf(false)
        val requests = mutableListOf<Boolean>()
        compose.setContent {
            CodelabsUiKitTheme {
                ToggleChip("Favorites", selected.value, onSelectedChange = { requests += it })
            }
        }
        val chip = compose.onNodeWithText("Favorites")
        chip.assertIsNotSelected().performClick().assertIsNotSelected()
        compose.runOnIdle { selected.value = true }
        chip.assertIsSelected().performClick()
        compose.runOnIdle { assertEquals(listOf(true, false), requests) }
    }

    @Test
    fun segmentedChoiceRowSelectsExactlyOneOption() {
        val selected = mutableStateOf("Recent")
        compose.setContent {
            CodelabsUiKitTheme {
                SegmentedChoiceRow(
                    options = listOf("Recent", "Upcoming"),
                    selected = selected.value,
                    onSelect = { selected.value = it },
                    label = { it },
                )
            }
        }
        compose.onNodeWithText("Recent").assertIsSelected()
        compose.onNodeWithText("Upcoming").assertIsNotSelected().performClick().assertIsSelected()
        compose.onNodeWithText("Recent").assertIsNotSelected()
    }

    @Test
    fun selectableListItemExposesSelectionAndKeepsTouchTargetAtLargeFontScale() {
        var clicks = 0
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, 2f)) {
                CodelabsUiKitTheme {
                    Column {
                        SelectableListItem("Indonesia", selected = true, onClick = { clicks++ }, supporting = "ID")
                        SelectableListItem("France", selected = false, onClick = {})
                    }
                }
            }
        }
        compose.onNodeWithText("Indonesia").assertIsSelected().assertHeightIsAtLeast(48.dp).performClick()
        compose.onNodeWithText("France").assertIsNotSelected().assertHeightIsAtLeast(48.dp)
        compose.runOnIdle { assertEquals(1, clicks) }
    }

    @Test
    fun contentDialogRendersContentAndRoutesBothActions() {
        val events = mutableListOf<String>()
        val canConfirm = mutableStateOf(false)
        compose.setContent {
            CodelabsUiKitTheme {
                ContentDialog(
                    title = "Find places",
                    onDismissRequest = { events += "dismissRequest" },
                    dismissText = "Back",
                    onDismissButtonClick = { events += "back" },
                    confirmText = "Open",
                    onConfirm = { events += "confirm" },
                    confirmEnabled = canConfirm.value,
                ) {
                    Text("Dialog body")
                }
            }
        }
        compose.onNodeWithText("Dialog body").assertExists()
        compose.onNodeWithText("Open").assertIsNotEnabled()
        compose.onNodeWithText("Back").performClick()
        compose.runOnIdle { canConfirm.value = true }
        compose.onNodeWithText("Open").performClick()
        compose.runOnIdle { assertEquals(listOf("back", "confirm"), events) }
    }

    @Test
    fun linearLoadingBarRenders() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CodelabsUiKitTheme {
                Column {
                    LinearLoadingBar()
                    Text("Loading")
                }
            }
        }
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithText("Loading").assertExists()
    }
}
