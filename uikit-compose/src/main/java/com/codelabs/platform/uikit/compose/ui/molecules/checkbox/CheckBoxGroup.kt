package com.codelabs.platform.uikit.compose.ui.molecules.checkbox

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CheckboxColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.tooling.preview.Preview

/**
 * add the label in getLabel parameter using T data
 * default isEnabled is true but you can override this param using T data
 * default isCheck is false but you can override this param using T data
 * modifier is for checkbox modifier
 * override the colors parameter to override or change the color of checkbox
 * onclick return index and boolean
 * see CheckBoxGroupPreview class for the example
 */
@Composable
fun <T : Any> CheckBoxGroup(
    modifier: Modifier = Modifier,
    items: List<T>,
    label: ((T) -> String)? = null,
    description: ((T) -> String)? = null,
    isEnabled: ((T) -> Boolean)? = null,
    isCheck: ((T) -> Boolean)? = null,
    colors: CheckboxColors = defaultCheckBoxColor(),
    onClick: ((index: Int, checkState: Boolean) -> Unit)?,
) {
    LazyColumn {
        itemsIndexed(items) { index, item ->
            CheckBox(
                modifier = modifier,
                label = label?.let {
                    it(item)
                },
                description = description?.let {
                    it(item)
                },
                isEnabled = isEnabled?.let {
                    it(item)
                } ?: true,
                isChecked = isCheck?.let {
                    it(item)
                } ?: false,
                colors = colors,
                onClick = { checkState ->
                    onClick?.let { it(index, checkState) }
                }
            )
        }
    }
}

/**
 * add the label in getLabel parameter using T data
 * default isEnabled is true but you can override this param using T data
 * default isCheck is false but you can override this param using T data
 * modifier is for checkbox modifier
 * override the colors parameter to override or change the color of checkbox
 * onclick return index and ToggleableState [On, Off, Indeterminate]
 * see IndeterminateCheckBoxGroupPreview class for the example
 */
@Composable
fun <T : Any> IndeterminateCheckBoxGroup(
    modifier: Modifier = Modifier,
    items: List<T>,
    label: ((T) -> String)? = null,
    description: ((T) -> String)? = null,
    isEnabled: ((T) -> Boolean)? = null,
    isCheck: ((T) -> Boolean)? = null,
    colors: CheckboxColors = defaultCheckBoxColor(),
    onClick: ((index: Int, state: ToggleableState) -> Unit)?,
) {
    LazyColumn {
        itemsIndexed(items) { index, item ->
            IndeterminateCheckBox(
                modifier = modifier,
                label = label?.let {
                    it(item)
                },
                description = description?.let {
                    it(item)
                },
                isEnabled = isEnabled?.let {
                    it(item)
                } ?: true,
                isCheck = isCheck?.let {
                    it(item)
                } ?: false,
                colors = colors,
                onClick = { state ->
                    onClick?.let { it(index, state) }
                }
            )
        }
    }
}

@Preview
@Composable
private fun CheckBoxGroupPreview() {
    val item = listOf(
        Pair("Bulbasaour", true),
        Pair("Ivysaur", true),
        Pair("Venosaur", true),
        Pair("Charmender", true),
        Pair("Charmeleon", false),
        Pair("Charizard", false),
        Pair("Squirtle", true),
        Pair("Wartotle", true),
        Pair("Blastoise", true)
    )
    CheckBoxGroup(
        items = item,
        label = { it.first },
        description = { it.first + " description" },
        isEnabled = { it.second },
        isCheck = { !it.second },
        onClick = { index, checkState ->
            println("${item[index]} $checkState")
        },
    )
}

@Preview
@Composable
private fun IndeterminateCheckBoxGroupPreview() {
    val item = listOf(
        Pair("Bulbasaour", true),
        Pair("Ivysaur", true),
        Pair("Venosaur", true),
        Pair("Charmender", true),
        Pair("Charmeleon", false),
        Pair("Charizard", false),
        Pair("Squirtle", true),
        Pair("Wartotle", true),
        Pair("Blastoise", true)
    )
    IndeterminateCheckBoxGroup(
        items = item,
        label = { it.first },
        description = { it.first + " description" },
        isEnabled = { it.second },
        onClick = { index, checkState ->
            println("${item[index]} $checkState")
        },
    )
}
