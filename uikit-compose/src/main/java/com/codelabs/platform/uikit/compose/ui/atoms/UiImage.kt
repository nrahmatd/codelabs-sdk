package com.codelabs.platform.uikit.compose.ui.atoms

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.codelabs.platform.uikit.compose.theme.dimens
import com.codelabs.platform.uikit.compose.uimodel.ImageSource

@Preview(showBackground = true)
@Composable
private fun UiImagePreview() {
    Column(
        modifier = Modifier
            .padding(all = MaterialTheme.dimens.distance16dp),
        verticalArrangement = Arrangement.spacedBy(
            space = MaterialTheme.dimens.distance16dp
        )
    ) {

        // Drawable image
        UiImage(
            modifier = Modifier.size(size = MaterialTheme.dimens.distance64dp),
            source = ImageSource.Drawable(
                resId = android.R.drawable.ic_menu_gallery
            )
        )

        // Icon image (tinted)
        UiImage(
            modifier = Modifier.size(size = MaterialTheme.dimens.distance32dp),
            source = ImageSource.Icon(
                resId = android.R.drawable.ic_dialog_info,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            contentDescription = "Info icon"
        )

        // URL image with placeholder (preview-safe)
        UiImage(
            modifier = Modifier.size(size = MaterialTheme.dimens.distance98dp),
            source = ImageSource.Url(
                value = "https://example.com/preview"
            ),
            placeholder = ImageSource.Drawable(
                resId = android.R.drawable.ic_menu_report_image
            )
        )

        // URL image with default error
        UiImage(
            modifier = Modifier.size(MaterialTheme.dimens.distance48dp),
            source = ImageSource.Url(
                value = "https://example.com/error"
            )
            // error uses default android.R.drawable.stat_notify_error
        )
    }
}

/**
 * Source of the image to render.
 *
 * @param modifier Modifier for sizing, layout, or interaction.
 * @param source Image to render, defined by [ImageSource] (URL, drawable, or icon).
 * @param contentScale Scaling strategy applied to the image bounds.
 * @param contentDescription Accessibility description for the image.
 * @param placeholder Placeholder shown while loading a remote image.
 *                    Used only when [source] is [ImageSource.Url].
 * @param error Image shown when a remote image fails to load.
 *              Used only when [source] is [ImageSource.Url].
 */
@Composable
fun UiImage(
    modifier: Modifier = Modifier,
    source: ImageSource,
    contentScale: ContentScale = ContentScale.Fit,
    contentDescription: String? = null,
    placeholder: ImageSource? = null,
    error: ImageSource = ImageSource.Icon(resId = android.R.drawable.ic_menu_report_image)
) {
    val isPreview = LocalInspectionMode.current

    when (source) {
        is ImageSource.Url -> {
            if (isPreview) {
                // Preview mode: skip Coil, just show error
                error.asPainter()?.let {
                    Image(
                        painter = it,
                        contentDescription = contentDescription,
                        modifier = modifier,
                        contentScale = contentScale
                    )
                }
            } else {
                AsyncImage(
                    model = ImageRequest.Builder(context = LocalContext.current)
                        .data(data = source.value)
                        .crossfade(enable = true)
                        .build(),
                    contentDescription = contentDescription,
                    modifier = modifier,
                    contentScale = contentScale,
                    placeholder = placeholder?.asPainter(),
                    error = error.asPainter()
                )
            }
        }

        is ImageSource.Drawable -> {
            Image(
                painter = painterResource(source.resId),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )
        }

        is ImageSource.Icon -> {
            Image(
                painter = painterResource(source.resId),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale,
                colorFilter = source.tint?.let { ColorFilter.tint(color = it) }
            )
        }
    }
}

/**
 * Converts an [ImageSource] into a [androidx.compose.ui.graphics.painter.Painter] when possible.
 *
 * Used for placeholders and error images in remote image loading.
 * URL sources are intentionally ignored since Coil manages them internally.
 */
@Composable
private fun ImageSource.asPainter() = when (this) {
    is ImageSource.Drawable -> painterResource(resId)
    is ImageSource.Icon -> painterResource(resId)
    is ImageSource.Url -> null
}
