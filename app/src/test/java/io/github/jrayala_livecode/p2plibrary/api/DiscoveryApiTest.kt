package io.github.jrayala_livecode.p2plibrary.api

import io.github.jrayala_livecode.p2plibrary.server.ServerUrl
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.create

class DiscoveryApiTest {
    @Test
    fun mapsHomeAndExplore() = runBlocking {
        MockWebServer().use { web ->
            web.start()
            web.enqueue(
                MockResponse(
                    body = """{"counts":{"tracks":2,"albums":1,"artists":1},"listenAgain":[],"recentAlbums":[],
                    "recentTracks":[],"downloads":[{"jobId":"j","recordingMbid":"r","releaseMbid":null,"title":"t",
                    "artistName":"a","albumTitle":null,"coverUrl":null,"status":"queued","progress":0,"error":null}],
                    "playlists":[{"id":"p","name":"Mix","description":null,"trackCount":3,"coverUrl":null,
                    "updatedAt":"2026-12-01 10:00:00"}]}""",
                ),
            )
            web.enqueue(
                MockResponse(body = """{"youMightLike":[],"somethingDifferent":null,"available":false,"source":"musicbrainz"}"""),
            )
            val server = ServerUrl.parse(web.url("/").toString())!!
            val api = ApiFactory(OkHttpClient()).retrofit(server).create<DiscoveryApi>()

            runBlocking {
                val home = api.home()
                assertEquals(3, home.playlists.single().trackCount)
                assertEquals("queued", home.downloads.single().status)
                assertNull(api.explore().somethingDifferent)
            }
        }
    }
}
