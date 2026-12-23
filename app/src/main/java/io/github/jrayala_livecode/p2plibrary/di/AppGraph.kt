package io.github.jrayala_livecode.p2plibrary.di

import android.content.Context
import io.github.jrayala_livecode.p2plibrary.api.ApiFactory
import io.github.jrayala_livecode.p2plibrary.api.CancelApi
import io.github.jrayala_livecode.p2plibrary.actions.MusicActions
import io.github.jrayala_livecode.p2plibrary.api.CatalogApi
import io.github.jrayala_livecode.p2plibrary.api.DownloadApi
import io.github.jrayala_livecode.p2plibrary.api.PlaylistApi
import io.github.jrayala_livecode.p2plibrary.api.DiscoveryApi
import io.github.jrayala_livecode.p2plibrary.api.LibraryApi
import io.github.jrayala_livecode.p2plibrary.api.ListenApi
import io.github.jrayala_livecode.p2plibrary.api.PlayApi
import io.github.jrayala_livecode.p2plibrary.playback.JobCanceller
import io.github.jrayala_livecode.p2plibrary.playback.MediaPlayerController
import io.github.jrayala_livecode.p2plibrary.playback.PlayerController
import io.github.jrayala_livecode.p2plibrary.playback.ResolveBoard
import io.github.jrayala_livecode.p2plibrary.playback.StreamLocator
import io.github.jrayala_livecode.p2plibrary.playback.StreamServer
import io.github.jrayala_livecode.p2plibrary.playback.TrackResolver
import io.github.jrayala_livecode.p2plibrary.api.SystemApi
import io.github.jrayala_livecode.p2plibrary.api.defaultHttpClient
import io.github.jrayala_livecode.p2plibrary.server.DataStoreServerStore
import io.github.jrayala_livecode.p2plibrary.server.ServerStore
import io.github.jrayala_livecode.p2plibrary.server.ServerUrl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** The single composition root. */
class AppGraph(context: Context) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val http = defaultHttpClient()
    private val apis = ApiFactory(http)
    val serverStore: ServerStore = DataStoreServerStore(context.applicationContext)

    val resolveBoard = ResolveBoard()
    val streamLocator = StreamLocator({ sessions.value?.session?.stream }, resolveBoard)
    val player: PlayerController =
        MediaPlayerController(context.applicationContext, scope) { sessions.value?.session?.server?.resolve(it) }

    /** Null until loaded; [SessionState.session] is null when no server is configured. */
    val sessions = serverStore.server
        .map { SessionState(it?.let(::session)) }
        .stateIn(scope, SharingStarted.Eagerly, null)

    val activeSession: Flow<Session?> = sessions.filterNotNull().map { it.session }

    suspend fun health(server: ServerUrl) =
        apis.retrofit(server).create(SystemApi::class.java).health()

    private fun session(server: ServerUrl): Session {
        val retrofit = apis.retrofit(server)
        val playlists = retrofit.create(PlaylistApi::class.java)
        val downloads = retrofit.create(DownloadApi::class.java)
        return Session(
            server = server,
            library = retrofit.create(LibraryApi::class.java),
            catalog = retrofit.create(CatalogApi::class.java),
            stream = StreamServer(server, TrackResolver(retrofit.create(PlayApi::class.java))),
            discovery = retrofit.create(DiscoveryApi::class.java),
            playlists = playlists,
            downloads = downloads,
            actions = MusicActions(playlists, downloads),
            canceller = JobCanceller(retrofit.create(CancelApi::class.java)),
            listen = retrofit.create(ListenApi::class.java),
        )
    }
}

data class SessionState(val session: Session?)
