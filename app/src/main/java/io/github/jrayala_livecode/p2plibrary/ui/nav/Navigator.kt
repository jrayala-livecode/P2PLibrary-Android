package io.github.jrayala_livecode.p2plibrary.ui.nav

import android.net.Uri
import androidx.navigation.NavHostController
import io.github.jrayala_livecode.p2plibrary.api.AlbumItem
import io.github.jrayala_livecode.p2plibrary.api.ArtistItem

object Routes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val LIBRARY = "library"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
    const val PLAYER = "player"
    const val DOWNLOADS = "downloads"
    const val PLAYLIST = "playlist/{id}"
    const val ALBUM = "album/{kind}/{key}"
    const val ARTIST = "artist/{mbid}"
    const val ARTIST_SONGS = "artist-songs/{name}"
    const val SONG = "song/{mbid}"
}

class Navigator(private val nav: NavHostController) {
    fun album(key: String, kind: String) = nav.navigate("album/$kind/${Uri.encode(key)}")

    /** Last.fm suggestions have no catalog page, so they open as a search. */
    fun album(album: AlbumItem) =
        if (album.key.startsWith("lf:")) search("${album.artistName} ${album.title}")
        else album(album.key, album.kind)

    fun artist(artist: ArtistItem) = artist(artist.artistMbid, artist.name)

    fun artist(mbid: String?, name: String) = nav.navigate(
        if (mbid.isNullOrBlank()) "artist-songs/${Uri.encode(name)}" else "artist/${Uri.encode(mbid)}",
    )

    fun song(mbid: String) = nav.navigate("song/${Uri.encode(mbid)}")

    fun search(query: String = "") {
        nav.navigate("${Routes.SEARCH}?q=${Uri.encode(query)}")
    }

    fun player() {
        nav.navigate(Routes.PLAYER) { launchSingleTop = true }
    }

    fun downloads() = nav.navigate(Routes.DOWNLOADS)

    fun playlist(id: String) = nav.navigate("playlist/${Uri.encode(id)}")

    fun settings() = nav.navigate(Routes.SETTINGS)

    fun back() {
        nav.popBackStack()
    }
}
