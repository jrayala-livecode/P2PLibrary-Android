package io.github.jrayala_livecode.p2plibrary.api

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

@Serializable
data class PlaylistName(val name: String)

/** Creating and renaming answer with the raw row; only these fields are used. */
@Serializable
data class CreatedPlaylist(val id: String, val name: String)

@Serializable
data class PlaylistTrack(
    val recordingMbid: String,
    val releaseMbid: String? = null,
    val title: String,
    val artistName: String,
    val artistMbid: String? = null,
    val durationSec: Int? = null,
)

@Serializable
data class AddTracks(val tracks: List<PlaylistTrack>)

@Serializable
data class AddResult(val added: Int = 0, val skipped: Int = 0)

@Serializable
data class MoveTrack(val recordingMbid: String, val toIndex: Int)

interface PlaylistApi {
    @GET("api/playlists")
    suspend fun playlists(): List<PlaylistSummary>

    @GET("api/playlists/{id}")
    suspend fun playlist(@Path("id") id: String): PlaylistSummary

    @GET("api/playlists/{id}/tracks")
    suspend fun tracks(@Path("id") id: String, @Query("offset") offset: Int, @Query("limit") limit: Int): Page<TrackItem>

    @POST("api/playlists")
    suspend fun create(@Body body: PlaylistName): CreatedPlaylist

    @PATCH("api/playlists/{id}")
    suspend fun rename(@Path("id") id: String, @Body body: PlaylistName): CreatedPlaylist

    @DELETE("api/playlists/{id}")
    suspend fun delete(@Path("id") id: String): Unit

    @POST("api/playlists/{id}/tracks")
    suspend fun add(@Path("id") id: String, @Body body: AddTracks): AddResult

    @DELETE("api/playlists/{id}/tracks/{mbid}")
    suspend fun remove(@Path("id") id: String, @Path("mbid") recordingMbid: String): Unit

    @PUT("api/playlists/{id}/tracks/move")
    suspend fun move(@Path("id") id: String, @Body body: MoveTrack): Unit
}
