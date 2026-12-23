package io.github.jrayala_livecode.p2plibrary.api

import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface LibraryApi {
    @GET("api/library/tracks")
    suspend fun tracks(
        @Query("offset") offset: Int,
        @Query("limit") limit: Int,
        @Query("sort") sort: String? = null,
        @Query("q") q: String? = null,
    ): Page<TrackItem>

    @GET("api/library/albums")
    suspend fun albums(
        @Query("offset") offset: Int,
        @Query("limit") limit: Int,
        @Query("sort") sort: String? = null,
        @Query("q") q: String? = null,
    ): Page<AlbumItem>

    @GET("api/library/artists")
    suspend fun artists(
        @Query("offset") offset: Int,
        @Query("limit") limit: Int,
        @Query("q") q: String? = null,
    ): Page<ArtistItem>

    @GET("api/library/artists/letters")
    suspend fun artistLetters(): List<LetterOffset>

    @GET("api/library/albums/{key}")
    suspend fun album(@Path("key") key: String): AlbumDetail

    @POST("api/library/scan")
    suspend fun scan(): ScanResult
}

interface CatalogApi {
    @GET("api/search/songs")
    suspend fun searchSongs(@Query("q") q: String, @Query("offset") offset: Int, @Query("limit") limit: Int): Page<TrackItem>

    @GET("api/search/albums")
    suspend fun searchAlbums(@Query("q") q: String, @Query("offset") offset: Int, @Query("limit") limit: Int): Page<AlbumItem>

    @GET("api/search/artists")
    suspend fun searchArtists(@Query("q") q: String, @Query("offset") offset: Int, @Query("limit") limit: Int): Page<ArtistItem>

    @GET("api/artists/{mbid}")
    suspend fun artist(@Path("mbid") mbid: String): ArtistDetail

    @GET("api/releases/{mbid}")
    suspend fun release(@Path("mbid") mbid: String, @Query("kind") kind: String): AlbumDetail

    @GET("api/recordings/{mbid}")
    suspend fun recording(@Path("mbid") mbid: String): RecordingDetail
}
