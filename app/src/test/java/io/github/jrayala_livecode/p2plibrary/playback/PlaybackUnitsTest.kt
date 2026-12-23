package io.github.jrayala_livecode.p2plibrary.playback

import android.os.Looper
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.test.core.app.ApplicationProvider
import org.robolectric.Shadows.shadowOf
import io.github.jrayala_livecode.p2plibrary.api.ApiFactory
import io.github.jrayala_livecode.p2plibrary.api.CancelApi
import io.github.jrayala_livecode.p2plibrary.api.TrackItem
import io.github.jrayala_livecode.p2plibrary.server.ServerUrl
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import retrofit2.create

@RunWith(RobolectricTestRunner::class)
class PlaybackUnitsTest {
    private fun ExoPlayer.playOrder() = generateSequence(currentTimeline.getFirstWindowIndex(true)) {
        currentTimeline.getNextWindowIndex(it, Player.REPEAT_MODE_OFF, true).takeIf { next -> next >= 0 }
    }.map { getMediaItemAt(it).mediaId }.toList()

    private fun item(id: String) = TrackItem(id, id, "a").toMediaItem { it }

    @Test
    fun shuffleKeepsTheCurrentSongFirstAndPlayNextReallyNext() {
        val player = ExoPlayer.Builder(ApplicationProvider.getApplicationContext()).build()
        player.addListener(QueuePolicy(player))
        // The playing song is the last in the playlist, the awkward case for "play next".
        player.setMediaItems(listOf("a", "b", "c", "d").map(::item), 3, 0)
        player.shuffleModeEnabled = true
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals("d", player.playOrder().first())

        player.addMediaItems(PlayOrder.PLAY_NEXT, listOf(item("next")))
        player.addMediaItems(listOf(item("last")))
        val order = player.playOrder()

        assertEquals(listOf("d", "next"), order.take(2))
        assertEquals("last", order.last())
        assertEquals(6, order.toSet().size)
        player.release()
    }

    @Test
    fun aSongSurvivesTheTripThroughThePlayer() {
        val track = TrackItem("r1", "Title", "Artist", "a1", "rel", albumTitle = "Al", durationSec = 61)
        val item = track.toMediaItem { it }
        assertEquals(track, item.toTrack())
        assertEquals(TrackRef("r1", "rel", false), TrackRef.from(item.localConfiguration!!.uri))
        assertEquals(item.localConfiguration!!.uri, item.buildUpon().setUri(null as String?).build().withTrackUri().localConfiguration!!.uri)
    }

    @Test
    fun stopIsOfferedOnlyWhenTheServerHasTheRoute() = runBlocking {
        fun probe(type: String, body: String): Boolean = MockWebServer().use { web ->
            web.start()
            web.enqueue(MockResponse.Builder().code(404).addHeader("Content-Type", type).body(body).build())
            val server = ServerUrl.parse(web.url("/").toString())!!
            val api = ApiFactory(OkHttpClient()).retrofit(server).create<CancelApi>()
            runBlocking { JobCanceller(api).isSupported() }
        }
        assertTrue(probe("application/json", """{"error":"not_found"}"""))
        assertFalse(probe("text/plain; charset=UTF-8", "404 Not Found"))
    }
}
