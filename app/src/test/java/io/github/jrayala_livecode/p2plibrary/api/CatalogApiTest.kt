package io.github.jrayala_livecode.p2plibrary.api

import io.github.jrayala_livecode.p2plibrary.server.ServerUrl
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.create

/** Payloads copied from the live server's GET responses. */
class CatalogApiTest {
    private val web = MockWebServer()
    private lateinit var library: LibraryApi
    private lateinit var catalog: CatalogApi

    @Before
    fun setUp() {
        web.start()
        val retrofit = ApiFactory(OkHttpClient()).retrofit(ServerUrl.parse(web.url("/").toString())!!)
        library = retrofit.create()
        catalog = retrofit.create()
    }

    @After
    fun tearDown() = web.close()

    private fun reply(body: String, code: Int = 200, retryAfter: String? = null) {
        val response = MockResponse.Builder().code(code).body(body)
        retryAfter?.let { response.addHeader("Retry-After", it) }
        web.enqueue(response.build())
    }

    @Test
    fun mapsAPageOfTracks() = runBlocking {
        reply(
            """{"total":2046,"offset":0,"items":[{"recordingMbid":"017ba126","title":"The Gift","artistName":"Shane Embury",
            "artistMbid":"40645e24","releaseMbid":"e226a408","releaseGroupMbid":null,"albumTitle":"Bridge",
            "coverUrl":"/api/art/release/e226a408","durationSec":444,"availability":"owned","jobId":null,"progress":null}]}""",
        )
        val page = library.tracks(0, 100, "title", "gift & co")

        assertEquals(2046, page.total)
        assertTrue(page.items.single().owned)
        assertNull(page.items.single().releaseGroupMbid)
        assertEquals("/api/library/tracks?offset=0&limit=100&sort=title&q=gift%20%26%20co", web.takeRequest().target)
    }

    @Test
    fun mapsAnArtistAndIgnoresNewFields() = runBlocking {
        reply(
            """{"artistMbid":"a","name":"N","imageUrl":"https://commons/x.jpg","bio":{"text":"T","source":"wikipedia"},
            "topTracks":[{"recordingMbid":"lf:x:y","title":"y","artistName":"x","availability":"missing"}],
            "albums":[{"key":"k","kind":"release-group","title":"A","artistName":"N","trackCount":null}],
            "suggestedArtists":[],"somethingNew":1}""",
        )
        val artist = catalog.artist("a")

        assertEquals("T", artist.bio?.text)
        assertFalse(artist.topTracks.single().playable)
        assertNull(artist.albums.single().trackCount)
    }

    @Test
    fun keepsLocalAlbumKeysInOnePathSegment() = runBlocking {
        reply("""{"key":"local:abc","kind":"local","title":"T","artistName":"A","tracks":[],"complete":false}""")
        assertFalse(library.album("local:abc").complete)
        assertEquals("/api/library/albums/local:abc", web.takeRequest().url.encodedPath)
    }

    @Test
    fun explainsErrors() = runBlocking {
        reply("""{"error":"musicbrainz_unavailable"}""", 503, "7")
        reply("""{"error":"not_found"}""", 404)
        reply("""{"error":"internal"}""", 500)
        val errors = (1..3).map { runCatching { catalog.recording("x") }.exceptionOrNull()!! }.map(ApiError::from)

        assertEquals(listOf(ApiError.Busy(7), ApiError.NotFound, ApiError.Server), errors)
    }
}
