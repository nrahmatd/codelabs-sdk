package com.codelabs.platform.uikit.compose.ui.atoms.button

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.R
import com.codelabs.platform.uikit.compose.enums.IconsGravity
import com.codelabs.platform.uikit.compose.theme.Grey400
import com.codelabs.platform.uikit.compose.theme.dimens

@Composable
fun FilterButton(
    modifier: Modifier = Modifier,
    text: String,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
    isFullWidth: Boolean = false,
    onClick: () -> Unit
) {
    SecondaryButton(
        modifier = modifier,
        text =  text,
        textStyle = textStyle,
        shape = RoundedCornerShape(MaterialTheme.dimens.distance64dp),
        borderStrokeColor = BorderStroke(MaterialTheme.dimens.distance2dp, Grey400),
        icon = R.drawable.codelabs_uikit_uikit_ic_filter,
        iconsGravity = IconsGravity.ICON_GRAVITY_TEXT_START,
        textColor = MaterialTheme.colorScheme.onSurface,
        expandIconContent = isFullWidth
    ) {
        onClick()
    }
}

@Preview
@Composable
private fun FilterButtonPreview() {
    FilterButton(
        text = "filter"
    ) {}
}
