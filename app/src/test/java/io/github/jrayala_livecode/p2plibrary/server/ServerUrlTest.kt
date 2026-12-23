package io.github.jrayala_livecode.p2plibrary.server

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ServerUrlTest {
    @Test
    fun addsSchemeAndTrailingSlash() {
        assertEquals("http://nas:8787/", ServerUrl.parse(" nas:8787 ")?.base)
        assertEquals("https://music.example.org/p2p/", ServerUrl.parse("https://music.example.org/p2p")?.base)
    }

    @Test
    fun rejectsNonAddresses() {
        listOf("", "two words", "ftp://nas", "http://user:pw@nas", "http://nas/?q=1").forEach {
            assertNull(it, ServerUrl.parse(it))
        }
    }

    @Test
    fun warnsOnlyForPublicCleartext() {
        listOf("192.168.1.5:8787", "100.101.1.2:8787", "nas:8787", "box.tail1.ts.net", "https://example.org")
            .forEach { assertFalse(it, ServerUrl.parse(it)!!.isPublicCleartext) }
        listOf("8.8.8.8:8787", "music.example.org").forEach {
            assertTrue(it, ServerUrl.parse(it)!!.isPublicCleartext)
        }
    }

    @Test
    fun resolvesRelativeAndAbsoluteUrls() {
        val server = ServerUrl.parse("nas:8787/p2p")!!
        assertEquals("http://nas:8787/p2p/api/media/1", server.resolve("/api/media/1"))
        assertEquals("https://cdn/x.jpg", server.resolve("https://cdn/x.jpg"))
        assertNull(server.resolve(null))
    }
}
