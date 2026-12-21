package com.codelabs.platform.uikit.compose

import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.font.FontWeight
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.codelabs.platform.uikit.utils.hasPdfExtension
import com.codelabs.platform.uikit.utils.htmlToAnnotatedText
import com.codelabs.platform.uikit.utils.isLocalFileUri
import com.codelabs.platform.uikit.utils.isWebUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UiKitUtilitiesTest {
    @Test
    fun classifiesAbsoluteWebAndLocalFileUris() {
        assertTrue("HTTPS://codelabs.example/docs".isWebUrl())
        assertFalse("httpish://codelabs.example".isWebUrl())
        assertFalse("https:relative".isWebUrl())
        assertFalse("https://name@codelabs.example".isWebUrl())
        assertTrue("file:///storage/Report.pdf".isLocalFileUri())
        assertFalse("file://remote.example/Report.pdf".isLocalFileUri())
        assertFalse("file:Report.pdf".isLocalFileUri())
    }

    @Test
    fun matchesPdfExtensionsInFileNamesAndPaths() {
        assertTrue("Quarterly Report.PDF".hasPdfExtension())
        assertTrue("https://codelabs.example/Report.pdf?source=docs#summary".hasPdfExtension())
        assertFalse("https://report.pdf".hasPdfExtension())
        assertFalse("report.pdf.txt".hasPdfExtension())
        assertFalse("not-a-pdf".hasPdfExtension())
    }

    @Test
    fun preservesStyleAndLetsTheHostHandleOnlyWebLinks() {
        val html = """<b>Codelabs</b> <a href="https://codelabs.example">Read</a> <a href="file:///data">Local</a>"""
        val submitted = mutableListOf<String>()
        val text = htmlToAnnotatedText(html) { submitted += it }

        assertEquals("Codelabs Read Local", text.text)
        assertTrue(text.spanStyles.any { it.item.fontWeight == FontWeight.Bold })
        val link = text.getLinkAnnotations(0, text.length).single().item as LinkAnnotation.Url
        link.linkInteractionListener?.onClick(link)
        assertEquals(listOf("https://codelabs.example"), submitted)

        val plain = htmlToAnnotatedText(html)
        assertTrue(plain.getLinkAnnotations(0, plain.length).isEmpty())
    }
}
