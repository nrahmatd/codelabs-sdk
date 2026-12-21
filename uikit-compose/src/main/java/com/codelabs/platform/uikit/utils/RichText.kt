package com.codelabs.platform.uikit.utils

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.LinkInteractionListener
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.fromHtml

/** Converts supported HTML markup to Compose text. Provide [onLinkClick] to enable web links. */
fun htmlToAnnotatedText(
    html: String,
    linkStyles: TextLinkStyles? = null,
    onLinkClick: ((String) -> Unit)? = null,
): AnnotatedString {
    return AnnotatedString.fromHtml(
        htmlString = html,
        linkStyles = linkStyles,
        linkInteractionListener = LinkInteractionListener { annotation ->
            val url = (annotation as? LinkAnnotation.Url)?.url
            if (url != null && url.isWebUrl()) onLinkClick?.invoke(url)
        },
    ).flatMapAnnotations { range ->
        val link = range.item as? LinkAnnotation
        when {
            link == null -> listOf(range)
            onLinkClick != null && link is LinkAnnotation.Url && link.url.isWebUrl() -> listOf(range)
            else -> emptyList()
        }
    }
}
