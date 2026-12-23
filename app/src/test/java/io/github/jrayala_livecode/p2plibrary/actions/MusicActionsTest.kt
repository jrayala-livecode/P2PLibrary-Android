package io.github.jrayala_livecode.p2plibrary.actions

import io.github.jrayala_livecode.p2plibrary.api.ApiFactory
import io.github.jrayala_livecode.p2plibrary.api.DownloadApi
import io.github.jrayala_livecode.p2plibrary.api.PlaylistApi
import io.github.jrayala_livecode.p2plibrary.api.TrackItem
import io.github.jrayala_livecode.p2plibrary.server.ServerUrl
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.create

/** Everything here changes server data, so it only ever runs against a fake. */
class MusicActionsTest {
    private val web = MockWebServer()
    private lateinit var actions: MusicActions
    private lateinit var playlists: PlaylistApi
    private val owned = TrackItem("o", "Owned", "A", availability = "owned")
    private val missing = TrackItem("m", "Missing", "A", releaseMbid = "rel")
    private val suggestion = TrackItem("lf:a:b", "b", "a")

    @Before
    fun setUp() {
        web.start()
        val retrofit = ApiFactory(OkHttpClient()).retrofit(ServerUrl.parse(web.url("/").toString())!!)
        playlists = retrofit.create()
        actions = MusicActions(playlists, retrofit.create<DownloadApi>())
    }

    @After
    fun tearDown() = web.close()

    private fun reply(body: String, code: Int = 200) =
        web.enqueue(MockResponse.Builder().code(code).body(body).build())

    private fun request() = web.takeRequest().let { "${it.method} ${it.target} ${it.body?.utf8().orEmpty()}".trim() }

    @Test
    fun createsAPlaylistThenAddsOnlyRealSongs() = runBlocking {
        reply("""{"id":"p1","name":"Mix","description":null,"created_at":"x","updated_at":"x"}""", 201)
        reply("""{"ok":true,"added":1,"skipped":1}""")

        val message = actions.addToNewPlaylist("Mix", listOf(owned, suggestion))

        assertEquals("Added 1 song to Mix (1 already there).", message)
        assertEquals("""POST /api/playlists {"name":"Mix"}""", request())
        assertEquals(
            """POST /api/playlists/p1/tracks {"tracks":[{"recordingMbid":"o","title":"Owned","artistName":"A"}]}""",
            request(),
        )
    }

    @Test
    fun downloadsOnlyWhatIsMissing() = runBlocking {
        reply("""{"status":"queued","jobId":"j"}""")
        assertEquals("Downloading 1 song.", actions.download(listOf(owned, missing)))
        assertEquals("""POST /api/download {"recordingMbid":"m","releaseMbid":"rel"}""", request())
        assertEquals("Already in your library.", actions.download(listOf(owned)))
        assertEquals(1, web.requestCount)
    }

    @Test
    fun downloadsAReleaseAndExplainsErrors() = runBlocking {
        reply("""{"queued":3}""")
        reply("", 503)
        assertEquals("Downloading 3 songs.", actions.downloadRelease("rel"))
        assertEquals("The music catalog is busy. Trying again shortly.".substringBefore('.'), actions.downloadRelease("rel").substringBefore('.'))
    }

    @Test
    fun editsPlaylists() = runBlocking {
        reply("""{"ok":true}""")
        reply("""{"ok":true}""")
        playlists.remove("p1", "m")
        playlists.move("p1", io.github.jrayala_livecode.p2plibrary.api.MoveTrack("o", 2))
        assertEquals("DELETE /api/playlists/p1/tracks/m", request())
        assertEquals("""PUT /api/playlists/p1/tracks/move {"recordingMbid":"o","toIndex":2}""", request())
    }
}
