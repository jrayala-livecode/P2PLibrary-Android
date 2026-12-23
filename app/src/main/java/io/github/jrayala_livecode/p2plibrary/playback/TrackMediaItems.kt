package io.github.jrayala_livecode.p2plibrary.playback

import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import io.github.jrayala_livecode.p2plibrary.api.TrackItem

private const val SCHEME = "p2p"
private const val RELEASE = "release"
private const val ARTIST_MBID = "artistMbid"
private const val DURATION = "durationSec"
private const val AVAILABILITY = "availability"

/** What the player loads; turned into a real address only when the song is about to play. */
data class TrackRef(val recordingMbid: String, val releaseMbid: String?, val owned: Boolean) {
    fun toUri(): Uri = Uri.Builder().scheme(SCHEME).authority("track").appendPath(recordingMbid)
        .apply { releaseMbid?.let { appendQueryParameter(RELEASE, it) } }
        .appendQueryParameter("owned", if (owned) "1" else "0")
        .build()

    companion object {
        fun from(uri: Uri): TrackRef? {
            if (uri.scheme != SCHEME) return null
            val mbid = uri.lastPathSegment ?: return null
            return TrackRef(mbid, uri.getQueryParameter(RELEASE), uri.getQueryParameter("owned") == "1")
        }
    }
}

fun TrackItem.toMediaItem(imageUrl: (String?) -> String?): MediaItem = MediaItem.Builder()
    .setMediaId(recordingMbid)
    .setUri(TrackRef(recordingMbid, releaseMbid, owned).toUri())
    .setMediaMetadata(
        MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artistName)
            .setAlbumTitle(albumTitle)
            .setArtworkUri(imageUrl(coverUrl)?.let(Uri::parse))
            .setDurationMs(durationSec?.let { it * 1000L })
            .setIsPlayable(true)
            .setIsBrowsable(false)
            .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
            .setExtras(
                Bundle().apply {
                    putString(RELEASE, releaseMbid)
                    putString(ARTIST_MBID, artistMbid)
                    putString(AVAILABILITY, availability)
                    durationSec?.let { putInt(DURATION, it) }
                },
            )
            .build(),
    )
    .build()

fun MediaItem.toTrack(): TrackItem {
    val data = mediaMetadata
    val extras = data.extras
    return TrackItem(
        recordingMbid = mediaId,
        title = data.title?.toString().orEmpty(),
        artistName = data.artist?.toString().orEmpty(),
        artistMbid = extras?.getString(ARTIST_MBID),
        releaseMbid = extras?.getString(RELEASE),
        albumTitle = data.albumTitle?.toString(),
        coverUrl = data.artworkUri?.toString(),
        durationSec = extras?.getInt(DURATION, 0)?.takeIf { it > 0 },
        availability = extras?.getString(AVAILABILITY) ?: "missing",
    )
}

/** Controllers may send items without their address; rebuild it from the metadata. */
fun MediaItem.withTrackUri(): MediaItem {
    val track = toTrack()
    return buildUpon().setUri(TrackRef(mediaId, track.releaseMbid, track.owned).toUri()).build()
}
