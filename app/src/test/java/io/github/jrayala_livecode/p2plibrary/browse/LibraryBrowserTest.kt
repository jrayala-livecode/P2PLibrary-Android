package io.github.jrayala_livecode.p2plibrary.browse

import android.content.Context
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.test.core.app.ApplicationProvider
import io.github.jrayala_livecode.p2plibrary.api.ApiFactory
import io.github.jrayala_livecode.p2plibrary.api.TrackItem
import io.github.jrayala_livecode.p2plibrary.playback.LibraryCallback
import io.github.jrayala_livecode.p2plibrary.playback.toMediaItem
import io.github.jrayala_livecode.p2plibrary.server.ServerUrl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import retrofit2.create
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit

private fun track(mbid: String) =
    """{"recordingMbid":"$mbid","title":"T $mbid","artistName":"A","availability":"owned"}"""

@RunWith(RobolectricTestRunner::class)
class LibraryBrowserTest {
    private val web = MockWebServer()
    private val methods = CopyOnWriteArrayList<String>()
    private lateinit var browser: LibraryBrowser
    private lateinit var source: BrowseSource

    @Before
    fun setUp() {
        web.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                methods += request.method
                val body = when (request.url.encodedPath) {
                    "/api/library/albums/k1" ->
                        """{"key":"k1","kind":"release","title":"Al","artistName":"A",
                        "tracks":[${track("r1")},${track("r2")},${track("lf:a:b")}]}"""
                    "/api/library/tracks" -> """{"total":0,"offset":0,"items":[]}"""
                    "/api/search/songs" -> """{"total":1,"offset":0,"items":[${track("s1")}]}"""
                    else -> return MockResponse(code = 404, body = "{}")
                }
                return MockResponse(body = body)
            }
        }
        web.start()
        val url = ServerUrl.parse(web.url("/").toString())!!
        val retrofit = ApiFactory(OkHttpClient()).retrofit(url)
        source = BrowseSource(
            retrofit.create(), retrofit.create(), retrofit.create(), retrofit.create(), url::resolve,
        ) { it.toMediaItem { image -> image } }
        browser = LibraryBrowser { source }
    }

    @After
    fun tearDown() = web.close()

    @Test
    fun rootHasFourTabs() = runBlocking {
        assertEquals(listOf("home", "albums", "artists", "playlists"), browser.children("root", 0, 100).map { it.mediaId })
    }

    @Test
    fun pickingASongQueuesItsAlbumFromThere() = runBlocking {
        val songs = browser.children("album|k1", 0, 100)
        assertEquals(listOf("song|r1|album|k1", "song|r2|album|k1"), songs.map { it.mediaId })

        val picked = browser.pick(SongId.from(songs[1].mediaId)!!)

        assertEquals(listOf("r1", "r2"), picked.items.map { it.mediaId })
        assertEquals(1, picked.start)
    }

    @Test
    fun anIdRememberedByTheCarStillWorksAfterARestart() = runBlocking {
        val picked = LibraryBrowser { source }.pick(SongId("r2", "album|k1"))

        assertEquals("r2", picked.items[picked.start].mediaId)
    }

    @Test
    fun voiceSearchFallsBackToTheCatalogAndOnlyReads() = runBlocking {
        assertEquals(listOf("s1"), browser.play("hello").items.map { it.mediaId })
        assertEquals(setOf("GET"), methods.toSet())
    }

    /** The path both the app and a car screen take to fill the queue. */
    @Test
    fun theCallbackExpandsACarPickAndLeavesTheAppsQueueAlone() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val player = ExoPlayer.Builder(context).build()
        val session = MediaSession.Builder(context, player).build()
        val info = MediaSession.ControllerInfo.createTestOnlyControllerInfo("car", 1, 1, 1, 1, true, Bundle.EMPTY, true)
        val callback = LibraryCallback(browser, CoroutineScope(Dispatchers.Unconfined))
        fun set(vararg items: MediaItem) =
            callback.onSetMediaItems(session, info, items.toList(), 0, 0).get(10, TimeUnit.SECONDS)

        val car = set(MediaItem.Builder().setMediaId("song|r2|album|k1").build())
        val app = set(source.playableItem(TrackItem("x", "X", "A")), source.playableItem(TrackItem("y", "Y", "A")))

        assertEquals(listOf("r1", "r2") to 1, car.mediaItems.map { it.mediaId } to car.startIndex)
        assertEquals(listOf("x", "y"), app.mediaItems.map { it.mediaId })
        assertEquals("p2p", app.mediaItems[0].localConfiguration?.uri?.scheme)
        session.release()
        player.release()
    }

    @Test
    fun withoutAServerItSaysSo() {
        assertThrows(NoServer::class.java) { runBlocking { LibraryBrowser { null }.children("albums", 0, 10) } }
    }
}
