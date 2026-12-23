package io.github.jrayala_livecode.p2plibrary.api

import kotlinx.serialization.Serializable
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

@Serializable
data class PlayRequest(val recordingMbid: String, val releaseMbid: String? = null)

/** ready | searching | queued | downloading | validating | failed */
@Serializable
data class PlayResult(
    val status: String,
    val streamUrl: String? = null,
    val jobId: String? = null,
    val error: String? = null,
)

/** One row of /api/downloads and /api/monitor; [endedAt] is only set for ended ones. */
@Serializable
data class DownloadItem(
    val jobId: String,
    val recordingMbid: String,
    val releaseMbid: String? = null,
    val title: String,
    val artistName: String,
    val albumTitle: String? = null,
    val coverUrl: String? = null,
    val status: String,
    /** 0.1–0.9 while the file transfers. */
    val progress: Double = 0.0,
    val error: String? = null,
    val endedAt: String? = null,
)

interface PlayApi {
    /** Starts a download when the song is missing. */
    @POST("api/play")
    suspend fun play(@Body body: PlayRequest): PlayResult

    @GET("api/jobs/{id}")
    suspend fun job(@Path("id") id: String): PlayResult

    @GET("api/downloads")
    suspend fun downloads(): List<DownloadItem>
}

/** Only on newer servers. */
interface CancelApi {
    @POST("api/jobs/{id}/cancel")
    suspend fun cancel(@Path("id") id: String): Response<ResponseBody>
}
