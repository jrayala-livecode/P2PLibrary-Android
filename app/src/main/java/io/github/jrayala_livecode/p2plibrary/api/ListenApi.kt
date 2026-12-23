package io.github.jrayala_livecode.p2plibrary.api

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.POST

@Serializable
data class Played(val recordingMbid: String)

@Serializable
data class ScrobbleProgress(
    val recordingMbid: String,
    val artist: String,
    val track: String,
    val album: String? = null,
    val durationSec: Int? = null,
    val positionSec: Double,
)

@Serializable
data class ScrobbleResult(val nowPlaying: Boolean = false, val scrobbled: Boolean = false)

/** What was listened to. The server decides when a play counts for Last.fm. */
interface ListenApi {
    @POST("api/history")
    suspend fun played(@Body body: Played): Unit

    @POST("api/scrobble/progress")
    suspend fun progress(@Body body: ScrobbleProgress): ScrobbleResult
}
