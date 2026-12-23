package io.github.jrayala_livecode.p2plibrary.api

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path

@Serializable
data class PlaylistSummary(
    val id: String,
    val name: String,
    val description: String? = null,
    val trackCount: Int = 0,
    val coverUrl: String? = null,
    val updatedAt: String? = null,
)

@Serializable
data class LibraryCounts(val tracks: Int = 0, val albums: Int = 0, val artists: Int = 0)

@Serializable
data class Home(
    val counts: LibraryCounts = LibraryCounts(),
    val listenAgain: List<TrackItem> = emptyList(),
    val recentAlbums: List<AlbumItem> = emptyList(),
    val recentTracks: List<TrackItem> = emptyList(),
    val downloads: List<DownloadItem> = emptyList(),
    val playlists: List<PlaylistSummary> = emptyList(),
)

@Serializable
data class Explore(
    val youMightLike: List<ArtistItem> = emptyList(),
    val somethingDifferent: ArtistItem? = null,
    val available: Boolean = false,
    /** lastfm | musicbrainz */
    val source: String? = null,
)

interface DiscoveryApi {
    @GET("api/home")
    suspend fun home(): Home

    @GET("api/explore")
    suspend fun explore(): Explore

    @GET("api/artists/{mbid}/related")
    suspend fun artistRelated(@Path("mbid") mbid: String): Related

    @GET("api/releases/{mbid}/related")
    suspend fun releaseRelated(@Path("mbid") mbid: String): Related

    @GET("api/library/albums/{key}/related")
    suspend fun libraryAlbumRelated(@Path("key") key: String): Related
}
