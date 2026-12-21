package com.codelabs.platform.uikit.compose.ui.atoms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.codelabs.platform.uikit.compose.theme.dimens

/**
 * A composable component that displays a circular avatar.
 *
 * This component shows either:
 * - An image loaded from a URL (using [AsyncImage]) if [imgUrl] is provided and not empty.
 * - A colored circle with centered initials text if [imgUrl] is null or empty.
 *
 * @param imgUrl The URL of the image to display. If empty or null, the component will show the initials instead.
 * @param initialText The fallback text (typically initials) to display when [imgUrl] is not available.
 * @param modifier Optional [Modifier] for styling and layout customization.
 *
 * Example usage:
 * ```
 * AvatarComponent(
 *     imgUrl = user.profilePhotoUrl,
 *     initialText = user.name.firstOrNull()?.toString()
 * )
 * ```
 */
@Composable
fun Avatar(
    imgUrl: String?,
    initialText: String?,
    modifier: Modifier = Modifier,
    textColor: Color = MaterialTheme.colorScheme.onPrimary,
    backgroundColor: Color = MaterialTheme.colorScheme.primary
) {

    if (imgUrl?.isEmpty() == false) {
        AsyncImage(
            model = imgUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size = MaterialTheme.dimens.distance64dp)
                .clip(shape = CircleShape)
        )
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(size = MaterialTheme.dimens.distance64dp)
                .clip(shape = CircleShape)
                .background(color = backgroundColor),
        ) {
            Text(
                text = initialText?.uppercase().orEmpty(),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun PreviewAvatar() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Avatar(
            imgUrl = "https://picsum.photos/200/300",
            initialText = null
        )

        Spacer(
            modifier = Modifier.size(size = MaterialTheme.dimens.distance16dp)
        )

        Avatar(
            imgUrl = null,
            initialText = "DE"
        )
    }
}
