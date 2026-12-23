package io.github.jrayala_livecode.p2plibrary.di

import io.github.jrayala_livecode.p2plibrary.actions.MusicActions
import io.github.jrayala_livecode.p2plibrary.api.CatalogApi
import io.github.jrayala_livecode.p2plibrary.api.DownloadApi
import io.github.jrayala_livecode.p2plibrary.api.PlaylistApi
import io.github.jrayala_livecode.p2plibrary.api.DiscoveryApi
import io.github.jrayala_livecode.p2plibrary.api.LibraryApi
import io.github.jrayala_livecode.p2plibrary.api.ListenApi
import io.github.jrayala_livecode.p2plibrary.playback.JobCanceller
import io.github.jrayala_livecode.p2plibrary.playback.StreamServer
import io.github.jrayala_livecode.p2plibrary.server.ServerUrl

/** Everything that talks to one configured server. */
data class Session(
    val server: ServerUrl,
    val library: LibraryApi,
    val catalog: CatalogApi,
    val stream: StreamServer,
    val discovery: DiscoveryApi,
    val playlists: PlaylistApi,
    val downloads: DownloadApi,
    val actions: MusicActions,
    val canceller: JobCanceller,
    val listen: ListenApi,
)
