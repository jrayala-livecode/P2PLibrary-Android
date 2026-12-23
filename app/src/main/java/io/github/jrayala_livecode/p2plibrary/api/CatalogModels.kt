package io.github.jrayala_livecode.p2plibrary.api

import kotlinx.serialization.Serializable

// Mirrors the server's src/catalog/items.ts, albumView.ts and the catalog routes.

@Serializable
data class Page<T>(val total: Int, val offset: Int, val items: List<T>)

@Serializable
data class TrackItem(
    val recordingMbid: String,
    val title: String,
    val artistName: String,
    val artistMbid: String? = null,
    val releaseMbid: String? = null,
    val releaseGroupMbid: String? = null,
    val albumTitle: String? = null,
    val coverUrl: String? = null,
    val durationSec: Int? = null,
    /** owned | missing | downloading | queued | failed */
    val availability: String = "missing",
    val jobId: String? = null,
    val progress: Double? = null,
) {
    val owned get() = availability == "owned"

    /** Last.fm suggestions without a MusicBrainz id cannot be played or downloaded. */
    val playable get() = !recordingMbid.startsWith("lf:")
}

@Serializable
data class AlbumItem(
    val key: String,
    /** release | release-group | local */
    val kind: String,
    val title: String,
    val artistName: String,
    val artistMbid: String? = null,
    val coverUrl: String? = null,
    val year: String? = null,
    val primaryType: String? = null,
    val availability: String = "missing",
    val ownedCount: Int = 0,
    val trackCount: Int? = null,
)

@Serializable
data class ArtistItem(
    val artistMbid: String? = null,
    val name: String,
    val imageUrl: String? = null,
    val disambiguation: String? = null,
    val trackCount: Int? = null,
    val albumCount: Int? = null,
)

@Serializable
data class AlbumDetail(
    val key: String,
    val kind: String,
    val title: String,
    val artistName: String,
    val artistMbid: String? = null,
    val coverUrl: String? = null,
    val year: String? = null,
    val releaseMbid: String? = null,
    val releaseGroupMbid: String? = null,
    val ownedCount: Int = 0,
    val trackCount: Int? = null,
    val complete: Boolean = true,
    /** loading | busy | unknown | untagged */
    val incompleteReason: String? = null,
    val tracks: List<TrackItem> = emptyList(),
    val extraTracks: List<TrackItem> = emptyList(),
)

@Serializable
data class Bio(val text: String, val source: String? = null)

@Serializable
data class ArtistDetail(
    val artistMbid: String,
    val name: String,
    val imageUrl: String? = null,
    val bio: Bio? = null,
    val topTracks: List<TrackItem> = emptyList(),
    val topTracksUnavailable: Boolean = false,
    val albums: List<AlbumItem> = emptyList(),
    val suggestedArtists: List<ArtistItem> = emptyList(),
)

@Serializable
data class Related(
    val artists: List<ArtistItem> = emptyList(),
    val albums: List<AlbumItem> = emptyList(),
    val tracks: List<TrackItem> = emptyList(),
)

@Serializable
data class RecordingDetail(
    val track: TrackItem,
    val artists: List<ArtistItem> = emptyList(),
    val albums: List<AlbumItem> = emptyList(),
    val tracks: List<TrackItem> = emptyList(),
)

@Serializable
data class LetterOffset(val letter: String, val offset: Int)

@Serializable
data class ScanResult(val scanned: Int = 0, val upserted: Int = 0)
