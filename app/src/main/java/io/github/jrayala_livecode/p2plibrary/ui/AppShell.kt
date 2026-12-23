package io.github.jrayala_livecode.p2plibrary.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.jrayala_livecode.p2plibrary.di.Session
import io.github.jrayala_livecode.p2plibrary.ui.common.LocalImageUrl
import io.github.jrayala_livecode.p2plibrary.ui.common.LocalTrackActions
import io.github.jrayala_livecode.p2plibrary.ui.nav.AppNavHost
import io.github.jrayala_livecode.p2plibrary.ui.nav.BottomBar
import io.github.jrayala_livecode.p2plibrary.ui.nav.Navigator
import io.github.jrayala_livecode.p2plibrary.ui.nav.Routes
import io.github.jrayala_livecode.p2plibrary.ui.player.MiniPlayerHost
import io.github.jrayala_livecode.p2plibrary.ui.player.PlayerDeps
import io.github.jrayala_livecode.p2plibrary.ui.selection.BulkAction
import io.github.jrayala_livecode.p2plibrary.ui.selection.LocalSelection
import io.github.jrayala_livecode.p2plibrary.ui.selection.Selection
import io.github.jrayala_livecode.p2plibrary.ui.selection.SelectionBar

/** The signed-in app: bars and screens for one server. */
@Composable
fun AppShell(session: Session, player: PlayerDeps, settings: @Composable (onDone: () -> Unit) -> Unit) {
    val controller = rememberNavController()
    val nav = remember(controller) { Navigator(controller) }
    val selection = remember { Selection() }
    val requests = rememberShellRequests(session.actions)
    val actions = remember(nav) { PlayingTrackActions(player.player, nav, selection, requests) }
    val entry by controller.currentBackStackEntryAsState()
    // Picked songs belong to the list they were picked from.
    LaunchedEffect(entry?.id) { selection.clear() }
    CompositionLocalProvider(
        LocalImageUrl provides session.server::resolve,
        LocalTrackActions provides actions,
        LocalSelection provides selection,
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(requests.messages) },
            bottomBar = {
                Column {
                    SelectionBar(
                        selection,
                        listOf(
                            BulkAction("Play") { actions.play(it, shuffle = false) },
                            BulkAction("Play next") { tracks -> player.player.playNext(tracks.filter { it.playable }) },
                            BulkAction("Queue") { tracks -> player.player.addToQueue(tracks.filter { it.playable }) },
                            BulkAction("Add to playlist", requests::addToPlaylist),
                            BulkAction("Download", requests::download),
                        ),
                    )
                    if (entry?.destination?.route != Routes.PLAYER) MiniPlayerHost(player, nav::player)
                    BottomBar(controller)
                }
            },
        ) { padding ->
            AppNavHost(
                controller, nav, session, player, settings,
                Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())
                    .consumeWindowInsets(padding),
            )
        }
        // Declared after the screens so that back clears the selection first.
        BackHandler(selection.active) { selection.clear() }
        requests.Picker(session.playlists)
    }
}
