package io.github.jrayala_livecode.p2plibrary.browse

import androidx.media3.common.MediaItem
import io.github.jrayala_livecode.p2plibrary.api.CatalogApi
import io.github.jrayala_livecode.p2plibrary.api.DiscoveryApi
import io.github.jrayala_livecode.p2plibrary.api.LibraryApi
import io.github.jrayala_livecode.p2plibrary.api.PlaylistApi
import io.github.jrayala_livecode.p2plibrary.api.TrackItem

/** What browsing reads from one server. */
class BrowseSource(
    val library: LibraryApi,
    val catalog: CatalogApi,
    val discovery: DiscoveryApi,
    val playlists: PlaylistApi,
    val imageUrl: (String?) -> String?,
    val playableItem: (TrackItem) -> MediaItem,
)

class NoServer : Exception("Open the app on your phone to set up your server.")
