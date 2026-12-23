package io.github.jrayala_livecode.p2plibrary.browse

/** A place in the browse tree, written as the media id car screens send back. */
sealed class BrowseNode(private val kind: String, private val arg: String? = null) {
    data object Root : BrowseNode("root")
    data object Home : BrowseNode("home")
    data object Songs : BrowseNode("songs")
    data object Albums : BrowseNode("albums")
    data object Artists : BrowseNode("artists")
    data object Playlists : BrowseNode("playlists")
    data class Album(val key: String) : BrowseNode("album", key)
    data class Artist(val name: String) : BrowseNode("artist", name)
    data class Playlist(val playlistId: String) : BrowseNode("playlist", playlistId)
    data class Search(val query: String) : BrowseNode("search", query)

    val id get() = if (arg == null) kind else "$kind|$arg"

    companion object {
        fun from(id: String): BrowseNode? {
            val arg = id.substringAfter('|', "")
            return when (id.substringBefore('|')) {
                "root" -> Root
                "home" -> Home
                "songs" -> Songs
                "albums" -> Albums
                "artists" -> Artists
                "playlists" -> Playlists
                "album" -> Album(arg)
                "artist" -> Artist(arg)
                "playlist" -> Playlist(arg)
                "search" -> Search(arg)
                else -> null
            }
        }
    }
}

/** A song as listed under [parent], so that picking it can queue the songs around it. */
data class SongId(val recordingMbid: String, val parent: String) {
    override fun toString() = "$PREFIX$recordingMbid|$parent"

    companion object {
        private const val PREFIX = "song|"

        fun from(id: String): SongId? {
            if (!id.startsWith(PREFIX)) return null
            val rest = id.removePrefix(PREFIX)
            return SongId(rest.substringBefore('|'), rest.substringAfter('|', ""))
        }
    }
}
