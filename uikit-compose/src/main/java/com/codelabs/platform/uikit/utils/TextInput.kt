package com.codelabs.platform.uikit.utils

import java.net.URI
import java.net.URISyntaxException

/** Classifies absolute HTTP and HTTPS URLs with a host. */
fun String.isWebUrl(): Boolean {
    val uri = toUriOrNull() ?: return false
    val webScheme = uri.scheme.equals("http", ignoreCase = true) ||
        uri.scheme.equals("https", ignoreCase = true)
    return webScheme && !uri.host.isNullOrEmpty() && uri.rawUserInfo == null &&
        (uri.port == -1 || uri.port in 1..65535)
}

/** Matches a filename or URI path with a .pdf extension. */
fun String.hasPdfExtension(): Boolean {
    val path = toUriOrNull()?.path ?: substringBefore('#').substringBefore('?')
    val name = path.substringAfterLast('/').substringAfterLast('\\')
    return name.length > 4 && name.endsWith(".pdf", ignoreCase = true)
}

/** Classifies an absolute local file URI. The host still controls access to the file. */
fun String.isLocalFileUri(): Boolean {
    val uri = toUriOrNull() ?: return false
    return uri.scheme.equals("file", ignoreCase = true) &&
        (uri.rawAuthority == null || uri.rawAuthority.equals("localhost", ignoreCase = true)) &&
        uri.path?.startsWith('/') == true && uri.rawQuery == null && uri.rawFragment == null
}

private fun String.toUriOrNull(): URI? = try {
    URI(this)
} catch (_: URISyntaxException) {
    null
}
