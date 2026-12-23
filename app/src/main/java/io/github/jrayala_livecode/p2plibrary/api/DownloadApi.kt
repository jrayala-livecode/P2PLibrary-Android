package io.github.jrayala_livecode.p2plibrary.api

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

@Serializable
data class Disk(val freeBytes: Long, val totalBytes: Long)

@Serializable
data class Monitor(
    val active: List<DownloadItem> = emptyList(),
    val failed: List<DownloadItem> = emptyList(),
    val finished: List<DownloadItem> = emptyList(),
    val disk: Disk? = null,
    val soulseekOk: Boolean = true,
)

@Serializable
data class ReleaseRequest(val releaseMbid: String, val kind: String? = null)

@Serializable
data class Queued(val queued: Int)

interface DownloadApi {
    @GET("api/monitor")
    suspend fun monitor(): Monitor

    @POST("api/download")
    suspend fun download(@Body body: PlayRequest): PlayResult

    @POST("api/download/release")
    suspend fun downloadRelease(@Body body: ReleaseRequest): Queued
}
