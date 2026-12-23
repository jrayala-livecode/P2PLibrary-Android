package io.github.jrayala_livecode.p2plibrary.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import io.github.jrayala_livecode.p2plibrary.actions.MusicActions
import io.github.jrayala_livecode.p2plibrary.api.PlaylistApi
import io.github.jrayala_livecode.p2plibrary.api.TrackItem
import io.github.jrayala_livecode.p2plibrary.ui.playlists.PlaylistPicker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Runs library changes, asking which playlist when needed, and reports the outcome. */
class ShellRequests(
    private val actions: MusicActions,
    private val scope: CoroutineScope,
    val messages: SnackbarHostState,
) : LibraryRequests {
    var picking by mutableStateOf<List<TrackItem>?>(null)
        private set

    override fun addToPlaylist(tracks: List<TrackItem>) {
        picking = tracks
    }

    override fun download(tracks: List<TrackItem>) = report { actions.download(tracks) }

    override fun downloadRelease(releaseMbid: String) = report { actions.downloadRelease(releaseMbid) }

    private fun report(action: suspend () -> String) {
        scope.launch { messages.showSnackbar(action()) }
    }

    @Composable
    fun Picker(playlists: PlaylistApi) {
        val tracks = picking ?: return
        PlaylistPicker(
            playlists,
            onPick = {
                picking = null
                report { actions.addToPlaylist(it.id, it.name, tracks) }
            },
            onNew = {
                picking = null
                report { actions.addToNewPlaylist(it, tracks) }
            },
            onDismiss = { picking = null },
        )
    }
}

@Composable
fun rememberShellRequests(actions: MusicActions): ShellRequests {
    val scope = rememberCoroutineScope()
    return remember(actions) { ShellRequests(actions, scope, SnackbarHostState()) }
}
