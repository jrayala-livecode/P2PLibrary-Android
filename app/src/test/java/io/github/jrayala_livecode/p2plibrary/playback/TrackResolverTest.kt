package io.github.jrayala_livecode.p2plibrary.playback

import io.github.jrayala_livecode.p2plibrary.api.DownloadItem
import io.github.jrayala_livecode.p2plibrary.api.PlayApi
import io.github.jrayala_livecode.p2plibrary.api.PlayRequest
import io.github.jrayala_livecode.p2plibrary.api.PlayResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import okhttp3.Headers
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

private class FakePlayApi(
    private val plays: ArrayDeque<() -> PlayResult>,
    private val jobs: ArrayDeque<() -> PlayResult> = ArrayDeque(),
) : PlayApi {
    var playCalls = 0
    override suspend fun play(body: PlayRequest): PlayResult {
        playCalls++
        return plays.removeFirst()()
    }

    override suspend fun job(id: String) = jobs.removeFirst()()
    override suspend fun downloads() =
        listOf(DownloadItem("j1", "r", title = "t", artistName = "a", status = "downloading", progress = 0.5))
}

private fun busy(): Nothing = throw HttpException(
    Response.error<Any>(
        "".toResponseBody(),
        okhttp3.Response.Builder()
            .code(503).message("busy").protocol(okhttp3.Protocol.HTTP_1_1)
            .request(okhttp3.Request.Builder().url("http://x/").build())
            .headers(Headers.headersOf("Retry-After", "4"))
            .build(),
    ),
)

@OptIn(ExperimentalCoroutinesApi::class)
class TrackResolverTest {
    private val states = mutableListOf<Resolving>()

    private fun result(status: String, url: String? = null, error: String? = null) =
        { PlayResult(status, url, "j1", error) }

    @Test
    fun ownedSongIsReadyAtOnce() = runTest {
        val api = FakePlayApi(ArrayDeque(listOf(result("ready", "/api/media/r"))))
        assertEquals("/api/media/r", TrackResolver(api).resolve("r", null, states::add))
        assertEquals(listOf("starting"), states.map { it.status })
    }

    @Test
    fun followsADownloadUntilItIsReady() = runTest {
        val api = FakePlayApi(
            ArrayDeque(listOf(result("queued"))),
            ArrayDeque(listOf(result("searching"), { throw IOException() }, result("downloading"), result("ready", "/m"))),
        )
        assertEquals("/m", TrackResolver(api).resolve("r", "rel", states::add))
        assertEquals("downloading", states.last().status)
        assertEquals(50, percent(states.last().progress!!))
        assertEquals("j1", states.last().jobId)
        assertEquals(1, api.playCalls)
    }

    @Test
    fun reportsAFailureInPlainWords() = runTest {
        val api = FakePlayApi(
            ArrayDeque(listOf(result("queued"))),
            ArrayDeque(listOf(result("failed", error = "no_candidates"))),
        )
        val failure = runCatching { TrackResolver(api).resolve("r", null, states::add) }.exceptionOrNull()
        assertEquals("Nobody on Soulseek is sharing this song right now.", failure?.message)
        assertEquals("no_candidates", (failure as ResolveFailed).code)
    }

    @Test
    fun waitsAsLongAsABusyServerAsks() = runTest {
        val api = FakePlayApi(ArrayDeque(listOf({ busy() }, result("ready", "/m"))))
        TrackResolver(api).resolve("r", null, states::add)
        assertEquals(4_000, currentTime)
        assertEquals("busy", states[1].status)
    }

    @Test
    fun doesNotRepeatAStartThatFailed() = runTest {
        val api = FakePlayApi(ArrayDeque(listOf({ throw IOException() })))
        runCatching { TrackResolver(api).resolve("r", null, states::add) }
        assertEquals(1, api.playCalls)
    }
}
