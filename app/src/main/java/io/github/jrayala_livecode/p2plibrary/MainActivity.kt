package io.github.jrayala_livecode.p2plibrary

import android.app.SearchManager
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.jrayala_livecode.p2plibrary.ui.AppShell
import io.github.jrayala_livecode.p2plibrary.playback.MediaPlayerController
import io.github.jrayala_livecode.p2plibrary.ui.common.LoadingView
import io.github.jrayala_livecode.p2plibrary.ui.player.PlayerDeps
import io.github.jrayala_livecode.p2plibrary.ui.setup.ServerSetup
import io.github.jrayala_livecode.p2plibrary.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val graph = (application as P2pApp).graph
        // Picks up whatever is already playing in the service.
        (graph.player as? MediaPlayerController)?.connect()
        // "Play <something>" from a voice assistant; skipped when the activity is only recreated.
        if (savedInstanceState == null && intent.action == MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH) {
            (graph.player as? MediaPlayerController)?.playSearch(intent.getStringExtra(SearchManager.QUERY).orEmpty())
        }
        setContent {
            AppTheme {
                val state by graph.sessions.collectAsStateWithLifecycle()
                val session = state?.session
                when {
                    state == null -> LoadingView()
                    session == null -> ServerSetup(graph, null, onDone = {})
                    // A different server starts with a clean slate.
                    else -> key(session.server) {
                        AppShell(session, PlayerDeps(graph.player, graph.resolveBoard)) { done -> ServerSetup(graph, session.server, done) }
                    }
                }
            }
        }
    }
}
