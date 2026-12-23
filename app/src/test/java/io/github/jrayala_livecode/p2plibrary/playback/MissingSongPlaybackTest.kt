package io.github.jrayala_livecode.p2plibrary.playback

import android.os.Looper
import androidx.media3.exoplayer.ExoPlayer
import androidx.test.core.app.ApplicationProvider
import io.github.jrayala_livecode.p2plibrary.api.ApiFactory
import io.github.jrayala_livecode.p2plibrary.api.PlayApi
import io.github.jrayala_livecode.p2plibrary.api.TrackItem
import io.github.jrayala_livecode.p2plibrary.server.ServerUrl
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okhttp3.OkHttpClient
import okio.Buffer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import retrofit2.create
import java.time.Duration
import java.util.concurrent.CopyOnWriteArrayList

/** A second of silence. */
private fun wav(): Buffer {
    val data = 16_000
    return Buffer().writeUtf8("RIFF").writeIntLe(36 + data).writeUtf8("WAVEfmt ").writeIntLe(16)
        .writeShortLe(1).writeShortLe(1).writeIntLe(8000).writeIntLe(16000).writeShortLe(2).writeShortLe(16)
        .writeUtf8("data").writeIntLe(data).write(ByteArray(data))
}

/** The real player against a fake server: play, follow the job, then stream the file. */
@RunWith(RobolectricTestRunner::class)
class MissingSongPlaybackTest {
    private val web = MockWebServer()
    private val requests = CopyOnWriteArrayList<String>()
    private val board = ResolveBoard()
    private lateinit var player: ExoPlayer

    @Volatile
    private var jobStatus = """{"status":"downloading","jobId":"j1"}"""

    @Before
    fun setUp() {
        web.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val path = request.url.encodedPath
                requests += "${request.method} $path"
                val body = when {
                    path == "/api/play" -> """{"status":"queued","jobId":"j1"}"""
                    path == "/api/jobs/j1" -> jobStatus
                    path == "/api/downloads" -> """[{"jobId":"j1","recordingMbid":"r1","title":"t","artistName":"a",
                        "status":"downloading","progress":0.5}]"""
                    else -> return MockResponse.Builder().addHeader("Content-Type", "audio/wav").body(wav()).build()
                }
                return MockResponse(body = body)
            }
        }
        web.start()
        val url = ServerUrl.parse(web.url("/").toString())!!
        val api = ApiFactory(OkHttpClient()).retrofit(url).create<PlayApi>()
        val server = StreamServer(url, TrackResolver(api))
        player = buildPlayer(ApplicationProvider.getApplicationContext(), StreamLocator({ server }, board))
    }

    @After
    fun tearDown() {
        player.release()
        web.close()
    }

    private fun await(what: String, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + 20_000
        while (!condition()) {
            check(System.currentTimeMillis() < end) { "Timed out waiting for $what: $requests" }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(20)
        }
    }

    private fun play() {
        player.setMediaItem(TrackItem("r1", "t", "a").toMediaItem { it })
        player.prepare()
        player.play()
    }

    @Test
    fun showsProgressThenStreamsTheDownloadedSong() {
        play()
        await("progress") { board.states.value["r1"]?.progress == 0.5 }
        jobStatus = """{"status":"ready","streamUrl":"/api/media/r1","jobId":"j1"}"""

        await("the stream") { "GET /api/media/r1" in requests }
        await("the board to clear") { board.states.value.isEmpty() }
        assertEquals(1, requests.count { it == "POST /api/play" })
    }

    @Test
    fun aFailedDownloadIsExplainedAndNotRetried() {
        jobStatus = """{"status":"failed","error":"no_candidates","jobId":"j1"}"""
        play()
        await("the error") { player.playerError != null }

        assertEquals("Nobody on Soulseek is sharing this song right now.", playbackMessage(player.playerError!!))
        Thread.sleep(1500)
        assertEquals(1, requests.count { it == "POST /api/play" })
        assertTrue(requests.none { it.startsWith("GET /api/media") })
    }
}
