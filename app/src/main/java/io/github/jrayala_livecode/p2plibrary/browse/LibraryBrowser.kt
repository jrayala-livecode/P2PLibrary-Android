package io.github.jrayala_livecode.p2plibrary.browse

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import io.github.jrayala_livecode.p2plibrary.api.TrackItem

private const val MAX_PAGE = 200

/** A queue built from a pick: [items] starting at [start]. */
data class Picked(val items: List<MediaItem>, val start: Int)

/** The browse tree and search behind car screens and other media browsers. Read-only. */
class LibraryBrowser(private val source: suspend () -> BrowseSource?) {
    /** Songs already listed, per parent id. */
    private val listed = mutableMapOf<String, List<TrackItem>>()

    fun forget() = listed.clear()

    private suspend fun server() = source() ?: throw NoServer()

    val root: MediaItem = folder(BrowseNode.Root, "P2PLibrary")

    suspend fun children(parentId: String, page: Int, pageSize: Int): List<MediaItem> {
        val node = BrowseNode.from(parentId) ?: return emptyList()
        if (node == BrowseNode.Root) return if (page == 0) TABS else emptyList()
        val api = server()
        val limit = pageSize.coerceIn(1, MAX_PAGE)
        val offset = page * limit
        fun <T> List<T>.page() = drop(offset).take(limit)
        return when (node) {
            BrowseNode.Albums -> api.library.albums(offset, limit).items.map {
                folder(
                    BrowseNode.Album(it.key), it.title, MediaMetadata.MEDIA_TYPE_ALBUM,
                    it.artistName, api.imageUrl(it.coverUrl),
                )
            }
            BrowseNode.Artists -> api.library.artists(offset, limit).items.map {
                folder(
                    BrowseNode.Artist(it.name), it.name, MediaMetadata.MEDIA_TYPE_ARTIST,
                    artwork = api.imageUrl(it.imageUrl),
                )
            }
            BrowseNode.Playlists -> api.playlists.playlists().page().map {
                folder(
                    BrowseNode.Playlist(it.id), it.name, MediaMetadata.MEDIA_TYPE_PLAYLIST,
                    artwork = api.imageUrl(it.coverUrl),
                )
            }
            BrowseNode.Home -> {
                val all = folder(BrowseNode.Songs, "All songs")
                val songs = songs(api, node, tracks(api, node, offset, limit), offset)
                if (page == 0) listOf(all) + songs else songs
            }
            else -> songs(api, node, tracks(api, node, offset, limit), offset)
        }
    }

    private suspend fun tracks(api: BrowseSource, node: BrowseNode, offset: Int, limit: Int): List<TrackItem> =
        when (node) {
            BrowseNode.Songs -> api.library.tracks(offset, limit).items
            is BrowseNode.Artist -> api.library.tracks(offset, limit, "album", node.name).items
            is BrowseNode.Playlist -> api.playlists.tracks(node.playlistId, offset, limit).items
            is BrowseNode.Album -> api.library.album(node.key).tracks.drop(offset).take(limit)
            BrowseNode.Home -> api.discovery.home()
                .let { it.listenAgain + it.recentTracks }
                .distinctBy { it.recordingMbid }.drop(offset).take(limit)
            // Your own songs first; the wider catalog only when you have none that match.
            is BrowseNode.Search -> api.library.tracks(offset, limit, null, node.query).items
                .ifEmpty { api.catalog.searchSongs(node.query, offset, limit).items }
            else -> emptyList()
        }

    private fun songs(api: BrowseSource, node: BrowseNode, tracks: List<TrackItem>, offset: Int): List<MediaItem> {
        val playable = tracks.filter { it.playable }
        listed[node.id] = if (offset == 0) playable else listed[node.id].orEmpty() + playable
        return playable.map {
            api.playableItem(it).buildUpon().setMediaId(SongId(it.recordingMbid, node.id).toString()).build()
        }
    }

    suspend fun item(id: String): MediaItem? {
        if (id == root.mediaId) return root
        TABS.firstOrNull { it.mediaId == id }?.let { return it }
        val song = SongId.from(id) ?: return null
        val picked = pick(song)
        return picked.items.getOrNull(picked.start)?.buildUpon()?.setMediaId(id)?.build()
    }

    /** The songs listed with the picked one, ready for the player. */
    suspend fun pick(song: SongId): Picked {
        val api = server()
        if (listed[song.parent].isNullOrEmpty()) children(song.parent, 0, MAX_PAGE)
        val list = listed[song.parent].orEmpty()
        val start = list.indexOfFirst { it.recordingMbid == song.recordingMbid }
        // Not on the first page any more: play just this song.
        if (start < 0) return Picked(listOf(api.playableItem(api.catalog.recording(song.recordingMbid).track)), 0)
        return Picked(list.map(api.playableItem), start)
    }

    /** "Play something" from a voice command; a blank query means anything of yours. */
    suspend fun play(query: String): Picked {
        val node = if (query.isBlank()) BrowseNode.Home else BrowseNode.Search(query)
        children(node.id, 0, MAX_PAGE)
        val api = server()
        return Picked(listed[node.id].orEmpty().map(api.playableItem), 0)
    }

    /** Results for a browser's search screen. */
    suspend fun search(query: String): List<MediaItem> =
        children(BrowseNode.Search(query).id, 0, MAX_PAGE)
}
