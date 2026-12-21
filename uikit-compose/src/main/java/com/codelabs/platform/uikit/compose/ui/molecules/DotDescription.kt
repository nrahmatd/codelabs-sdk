package com.codelabs.platform.uikit.compose.ui.molecules

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.compose.ui.atoms.DotIndicator

@Composable
fun DotDescription(
    description: String,
) {
    Row {
        DotIndicator(
            modifier = Modifier
                .padding(MaterialTheme.dimens.distance10dp)
                .size(MaterialTheme.dimens.distance8dp),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            style = MaterialTheme.typography.bodyLarge,
            text = description,
            lineHeight = 24.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
