package io.github.jrayala_livecode.p2plibrary.browse

import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata

internal fun folder(
    node: BrowseNode,
    title: String,
    type: Int = MediaMetadata.MEDIA_TYPE_FOLDER_MIXED,
    subtitle: String? = null,
    artwork: String? = null,
): MediaItem = MediaItem.Builder()
    .setMediaId(node.id)
    .setMediaMetadata(
        MediaMetadata.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setArtist(subtitle)
            .setArtworkUri(artwork?.let(Uri::parse))
            .setIsBrowsable(true)
            .setIsPlayable(false)
            .setMediaType(type)
            .build(),
    )
    .build()

/** The top level. Car screens show at most four tabs. */
internal val TABS = listOf(
    folder(BrowseNode.Home, "For you"),
    folder(BrowseNode.Albums, "Albums", MediaMetadata.MEDIA_TYPE_FOLDER_ALBUMS),
    folder(BrowseNode.Artists, "Artists", MediaMetadata.MEDIA_TYPE_FOLDER_ARTISTS),
    folder(BrowseNode.Playlists, "Playlists", MediaMetadata.MEDIA_TYPE_FOLDER_PLAYLISTS),
)
