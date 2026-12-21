package com.codelabs.platform.uikit.compose.ui.molecules.chipgroup

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.compose.theme.dimens

@Preview
@Composable
private fun ChoiceChipGroupWithBadgePreview() {
    ChoiceChipGroup(
        contentModifier = Modifier.padding(horizontal = MaterialTheme.dimens.distance2dp),
        initialSelectedIndex = 0,
        items = listOf(
            Triple(first = "Bulbasaour", second = true, third = "3"),
            Triple(first = "Ivysaur", second = true, third = null),
            Triple(first = "Venosaur", second = false, third = "5"),
        ),
        getLabel = { it.first },
        getBadge = { it.third },
        isMultipleLine = false,
        isEnabled = { it.second },
        rightIcon = {
            if (it) {
                Icon(
                    imageVector = Icons.Filled.Done,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        },
        onClick = {
            println(it)
        }
    )
}

@Preview
@Composable
private fun ChoiceChipGroupPreview() {
    ChoiceChipGroup(
        contentModifier = Modifier.padding(horizontal = MaterialTheme.dimens.distance2dp),
        items = listOf(
            Pair("Bulbasaour", true),
            Pair("Ivysaur", true),
            Pair("Venosaur", true),
            Pair("Charmender", true),
            Pair("Charmeleon", false),
            Pair("Charizard", false),
            Pair("Squirtle", true),
            Pair("Wartotle", true),
            Pair("Blastoise", true)
        ),
        getLabel = { it.first },
        isMultipleLine = true,
        isEnabled = { it.second },
        rightIcon = {
            if (it) {
                Icon(
                    imageVector = Icons.Filled.Done,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        },
        onClick = {
            println(it)
        }
    )
}

@Preview
@Composable
private fun FilterChipGroupPreview() {
    FilterChipGroup(
        contentModifier = Modifier.padding(horizontal = MaterialTheme.dimens.distance4dp),
        items = listOf(
            Pair("Bulbasaour", true),
            Pair("Ivysaur", true),
            Pair("Venosaur", true),
            Pair("Charmender", true),
            Pair("Charmeleon", false),
            Pair("Charizard", false),
            Pair("Squirtle", true),
            Pair("Wartotle", true),
            Pair("Blastoise", true)
        ),
        getLabel = { it.first },
        isMultipleLine = false,
        isEnabled = { it.second },
        rightIcon = {
            if (it) {
                Icon(
                    imageVector = Icons.Filled.Done,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        },
        onClick = {
            println(it)
        }
    )
}

@Preview
@Composable
private fun ActionChipGroupPreview() {
    ActionChipGroup(
        contentModifier = Modifier.padding(horizontal = MaterialTheme.dimens.distance4dp),
        items = listOf(
            Pair("Bulbasaour", true),
            Pair("Ivysaur", true),
            Pair("Venosaur", true),
            Pair("Charmender", true),
            Pair("Charmeleon", false),
            Pair("Charizard", false),
            Pair("Squirtle", true),
            Pair("Wartotle", true),
            Pair("Blastoise", true)
        ),
        getLabel = { it.first },
        isMultipleLine = false,
        isEnabled = { it.second },
        leftIcon = {
            Icon(
                imageVector = Icons.Filled.Face,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        onClick = {
            println(it)
        }
    )
}
