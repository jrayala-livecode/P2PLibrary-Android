package io.github.jrayala_livecode.p2plibrary.playback

import android.app.PendingIntent
import android.content.Intent
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import io.github.jrayala_livecode.p2plibrary.MainActivity
import io.github.jrayala_livecode.p2plibrary.P2pApp
import io.github.jrayala_livecode.p2plibrary.browse.BrowseSource
import io.github.jrayala_livecode.p2plibrary.browse.BrowseNode
import io.github.jrayala_livecode.p2plibrary.browse.LibraryBrowser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Owns the player, so music keeps going with the screen off or the app closed. */
class PlaybackService : MediaLibraryService() {
    private var session: MediaLibrarySession? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        val graph = (application as P2pApp).graph
        val player = buildPlayer(this, graph.streamLocator)
        player.addListener(QueuePolicy(player))
        scope.trackListening(player, ListenReporter({ graph.sessions.value?.session?.listen }, scope))
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
        )
        val browser = LibraryBrowser {
            graph.activeSession.first()?.run {
                val image = { url: String? -> url?.let(server::resolve) }
                BrowseSource(library, catalog, discovery, playlists, image) { it.toMediaItem(image) }
            }
        }
        session = MediaLibrarySession.Builder(this, player, LibraryCallback(browser, scope))
            .setSessionActivity(open)
            .build()
        // Songs from one server mean nothing to another.
        scope.launch {
            graph.activeSession.distinctUntilChangedBy { it?.server }.drop(1).collect {
                player.stop()
                player.clearMediaItems()
                graph.streamLocator.forget()
                browser.forget()
                session?.notifyChildrenChanged(BrowseNode.Root.id, Int.MAX_VALUE, null)
            }
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo) = session

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = session?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) stopSelf()
    }

    override fun onDestroy() {
        scope.cancel()
        session?.run {
            player.release()
            release()
        }
        session = null
        super.onDestroy()
    }
}
