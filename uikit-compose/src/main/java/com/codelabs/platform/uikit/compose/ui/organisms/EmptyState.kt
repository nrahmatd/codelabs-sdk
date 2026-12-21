package com.codelabs.platform.uikit.compose.ui.organisms

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.codelabs.platform.uikit.R
import com.codelabs.platform.uikit.compose.enums.IconsGravity
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.compose.ui.atoms.button.SecondaryButton

@Preview(showBackground = true)
@Composable
private fun EmptyScreenPreview() {
    EmptyScreen(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = MaterialTheme.dimens.distance16dp),
        imageId = R.drawable.codelabs_uikit_ic_empty_illustration,
        title = stringResource(id = R.string.codelabs_uikit_text_no_attachment),
        titleStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
        subtitle = stringResource(id = R.string.codelabs_uikit_prev_text_content_static_card),
        action = {
            SecondaryButton(
                modifier = Modifier
                    .fillMaxWidth(),
                text = "Button",
                expandIconContent = true,
                icon = R.drawable.codelabs_uikit_ic_media_picker_delete,
                iconSize = MaterialTheme.dimens.distance24dp,
                iconTint = MaterialTheme.colorScheme.primary.toArgb(),
                iconsGravity = IconsGravity.ICON_GRAVITY_TEXT_END,
                iconHorizontalAlignment = Arrangement.Absolute.SpaceAround,
                onClick = { }
            )
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun EmptyScreenFullScreenPreview() {
    EmptyScreen(
        imageId = R.drawable.codelabs_uikit_ic_empty_illustration,
        title = stringResource(id = R.string.codelabs_uikit_text_no_attachment),
        titleStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
        subtitle = stringResource(id = R.string.codelabs_uikit_prev_text_content_static_card),
        action = {
            SecondaryButton(
                modifier = Modifier
                    .fillMaxWidth(),
                text = "Button",
                expandIconContent = true,
                icon = R.drawable.codelabs_uikit_ic_media_picker_delete,
                iconSize = MaterialTheme.dimens.distance24dp,
                iconTint = MaterialTheme.colorScheme.primary.toArgb(),
                iconsGravity = IconsGravity.ICON_GRAVITY_TEXT_END,
                iconHorizontalAlignment = Arrangement.Absolute.SpaceAround,
                onClick = { }
            )
        },
    )
}

@Composable
fun EmptyScreen(
    modifier: Modifier = Modifier,
    imageModifier: Modifier = Modifier
        .widthIn(max = MaterialTheme.dimens.distance360dp),
    imageId: Int,
    title: String?,
    titleStyle: TextStyle = MaterialTheme.typography.titleLarge,
    subtitle: String?,
    subtitleStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    action: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = MaterialTheme.dimens.distance16dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            modifier = imageModifier,
            painter = painterResource(id = imageId),
            contentDescription = null,
        )
        if (title.isNullOrEmpty().not()) {
            Spacer(Modifier.height(MaterialTheme.dimens.distance16dp))

            Text(
                modifier = Modifier.fillMaxWidth(),
                text = title,
                textAlign = TextAlign.Center,
                style = titleStyle,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        if (subtitle.isNullOrEmpty().not()) {
            Spacer(Modifier.height(MaterialTheme.dimens.distance8dp))

            Text(
                modifier = Modifier.fillMaxWidth(),
                text = subtitle,
                textAlign = TextAlign.Center,
                style = subtitleStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (action != null) {
            Spacer(Modifier.height(MaterialTheme.dimens.distance16dp))
            action()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorStatePreview() {
    ErrorState(
        image = R.drawable.codelabs_uikit_ic_empty_illustration,
    )
}

@Composable
fun ErrorState(
    image: Int,
    errorMessage: String = "Something went wrong :("
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = image),
            contentDescription = null
        )
        Text(
            modifier = Modifier.padding(top = MaterialTheme.dimens.distance24dp),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            text = errorMessage
        )
    }
}
