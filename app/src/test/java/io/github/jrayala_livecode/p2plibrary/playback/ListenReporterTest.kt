package io.github.jrayala_livecode.p2plibrary.playback

import io.github.jrayala_livecode.p2plibrary.api.ApiFactory
import io.github.jrayala_livecode.p2plibrary.api.ListenApi
import io.github.jrayala_livecode.p2plibrary.api.Played
import io.github.jrayala_livecode.p2plibrary.api.ScrobbleProgress
import io.github.jrayala_livecode.p2plibrary.api.ScrobbleResult
import io.github.jrayala_livecode.p2plibrary.api.TrackItem
import io.github.jrayala_livecode.p2plibrary.server.ServerUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.create

private class FakeListenApi : ListenApi {
    val plays = mutableListOf<String>()
    val reports = mutableListOf<ScrobbleProgress>()
    override suspend fun played(body: Played) {
        plays += body.recordingMbid
    }

    override suspend fun progress(body: ScrobbleProgress): ScrobbleResult {
        reports += body
        return ScrobbleResult()
    }
}

class ListenReporterTest {
    private val api = FakeListenApi()
    private val reporter = ListenReporter({ api }, CoroutineScope(Dispatchers.Unconfined))
    private val track = TrackItem("r1", "Song", "Band", albumTitle = "Al", durationSec = 200)

    private fun listen(seconds: Int, fromMs: Long = 0) =
        repeat(seconds) { reporter.heard(track, fromMs + (it + 1) * 1000L, 200_000, 1000) }

    @Test
    fun logsOnceAndReportsEveryFiveSeconds() {
        listen(11)
        assertEquals(listOf("r1"), api.plays)
        assertEquals(listOf(1.0, 6.0, 11.0), api.reports.map { it.positionSec })
        assertEquals(ScrobbleProgress("r1", "Band", "Song", "Al", 200, 1.0), api.reports.first())
    }

    @Test
    fun seekingAheadDoesNotCountAsListening() {
        listen(6, fromMs = 150_000)
        assertEquals(listOf(1.0, 6.0), api.reports.map { it.positionSec })
    }

    @Test
    fun aRepeatIsANewPlay() {
        listen(2)
        reporter.reset()
        listen(1)
        assertEquals(listOf("r1", "r1"), api.plays)
    }

    @Test
    fun postsTheShapeTheServerExpects() = runBlocking {
        MockWebServer().use { web ->
            web.start()
            web.enqueue(MockResponse(body = """{"ok":true}"""))
            web.enqueue(MockResponse(body = """{"nowPlaying":true,"scrobbled":false}"""))
            val server = ServerUrl.parse(web.url("/").toString())!!
            val real = ApiFactory(OkHttpClient()).retrofit(server).create<ListenApi>()

            runBlocking {
                real.played(Played("r1"))
                assertEquals(true, real.progress(ScrobbleProgress("r1", "Band", "Song", positionSec = 2.0)).nowPlaying)
            }

            assertEquals("""{"recordingMbid":"r1"}""", web.takeRequest().body?.utf8())
            assertEquals(
                """{"recordingMbid":"r1","artist":"Band","track":"Song","positionSec":2.0}""",
                web.takeRequest().body?.utf8(),
            )
        }
    }
}
