package com.alkisstam.taskbar.service

import android.content.Intent
import android.net.Uri
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipboardShareActivityTest {

    private fun uri(scheme: String?, authority: String?): Uri = mockk {
        every { this@mockk.scheme } returns scheme
        every { this@mockk.authority } returns authority
    }

    @Test
    fun `file uri is rejected`() {
        assertFalse(ClipboardShareActivity.isAllowedStream(uri("file", null), "com.alkisstam.taskbar"))
    }

    @Test
    fun `own fileprovider uri is rejected`() {
        assertFalse(
            ClipboardShareActivity.isAllowedStream(
                uri("content", "com.alkisstam.taskbar.fileprovider"), "com.alkisstam.taskbar"
            )
        )
    }

    @Test
    fun `own fileprovider uri with a user prefix is rejected`() {
        assertFalse(
            ClipboardShareActivity.isAllowedStream(
                uri("content", "0@com.alkisstam.taskbar.fileprovider"), "com.alkisstam.taskbar"
            )
        )
    }

    @Test
    fun `caller-supplied referrer is not trusted`() {
        val referrer = mockk<Uri> { every { host } returns "com.example.bank" }
        val spoofed = mockk<Intent> {
            every { hasExtra(Intent.EXTRA_REFERRER) } returns true
            every { hasExtra(Intent.EXTRA_REFERRER_NAME) } returns false
        }
        val plain = mockk<Intent> { every { hasExtra(any()) } returns false }
        assertNull(ClipboardShareActivity.trustedReferrerHost(spoofed, referrer))
        assertEquals("com.example.bank", ClipboardShareActivity.trustedReferrerHost(plain, referrer))
    }

    @Test
    fun `other app content uri is allowed`() {
        assertTrue(
            ClipboardShareActivity.isAllowedStream(
                uri("content", "com.google.android.apps.photos.contentprovider"), "com.alkisstam.taskbar"
            )
        )
    }

    @Test
    fun `mime parameters are dropped so text plain with charset is inline text`() {
        assertEquals("text/plain", ClipboardShareActivity.baseMimeType("text/plain; charset=utf-8"))
        assertEquals("application/pdf", ClipboardShareActivity.baseMimeType("Application/PDF"))
        assertEquals(null, ClipboardShareActivity.baseMimeType(null))
    }
}
