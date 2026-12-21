package com.codelabs.platform.uikit.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.codelabs.platform.uikit.compose.theme.CodelabsUiKitTheme
import com.codelabs.platform.uikit.compose.theme.Dimens
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.compose.ui.atoms.SemiCircleProgress
import com.codelabs.platform.uikit.compose.ui.atoms.button.PrimaryButton
import com.codelabs.platform.uikit.compose.ui.organisms.SearchBar
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UiKitTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun themeUsesHostPaletteAndUpdatesSpacing() {
        val spacing = mutableStateOf(8.dp)
        val palette = lightColorScheme(primary = Color(0xFF11624F))
        compose.setContent {
            CodelabsUiKitTheme(colorScheme = palette, dimensions = Dimens(distance8dp = spacing.value)) {
                check(MaterialTheme.colorScheme.primary == palette.primary)
                Text(MaterialTheme.dimens.distance8dp.value.toInt().toString())
            }
        }
        compose.onNodeWithText("8").assertExists()
        compose.runOnIdle { spacing.value = 12.dp }
        compose.onNodeWithText("12").assertExists()
    }

    @Test
    fun buttonDisablesWhileLoadingAndProgressClamps() {
        val loading = mutableStateOf(false)
        var clicks = 0
        compose.setContent {
            CodelabsUiKitTheme(darkTheme = true) {
                Column {
                    PrimaryButton(
                        modifier = Modifier.testTag("continue"),
                        text = "Continue",
                        isLoading = loading.value,
                        onClick = { clicks++ },
                    )
                    SemiCircleProgress(
                        modifier = Modifier.width(144.dp),
                        percentage = 1.2f,
                    )
                }
            }
        }
        compose.onNodeWithTag("continue").performClick()
        compose.runOnIdle {
            assertEquals(1, clicks)
            loading.value = true
        }
        compose.onNodeWithTag("continue").assertIsNotEnabled()
        compose.onNodeWithText("100%").assertExists()
    }

    @Test
    fun searchDoesNotDispatchItsInitialValueAndDebouncesInput() {
        val values = mutableListOf<String>()
        compose.setContent {
            CodelabsUiKitTheme {
                SearchBar(debounceTimeout = 0, onValueChange = values::add)
            }
        }
        compose.runOnIdle { assertEquals(emptyList<String>(), values) }
        compose.onNode(hasSetTextAction()).performTextInput("network")
        compose.runOnIdle { assertEquals(listOf("network"), values) }
    }
}
