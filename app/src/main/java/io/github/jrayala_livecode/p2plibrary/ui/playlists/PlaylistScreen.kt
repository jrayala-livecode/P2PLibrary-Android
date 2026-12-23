package io.github.jrayala_livecode.p2plibrary.ui.playlists

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.jrayala_livecode.p2plibrary.api.PlaylistApi
import io.github.jrayala_livecode.p2plibrary.ui.common.LoadingView
import io.github.jrayala_livecode.p2plibrary.ui.common.LocalTrackActions
import io.github.jrayala_livecode.p2plibrary.ui.common.MenuAction
import io.github.jrayala_livecode.p2plibrary.ui.common.MessageView
import io.github.jrayala_livecode.p2plibrary.ui.common.OverflowMenu
import io.github.jrayala_livecode.p2plibrary.ui.common.ScreenHeader
import io.github.jrayala_livecode.p2plibrary.ui.common.TrackRow
import io.github.jrayala_livecode.p2plibrary.ui.nav.Navigator

@Composable
fun PlaylistScreen(api: PlaylistApi, nav: Navigator, id: String) {
    val model = viewModel { PlaylistViewModel(api, id) }
    val state by model.state.collectAsStateWithLifecycle()
    var renaming by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    val actions = LocalTrackActions.current
    LaunchedEffect(model) { model.load() }
    val playlist = state.playlist
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(playlist?.name ?: "Playlist", nav::back) {
            OverflowMenu("Playlist options") {
                listOf(MenuAction("Rename") { renaming = true }, MenuAction("Delete") { deleting = true })
            }
        }
        state.error?.let {
            MessageView(it, Modifier.padding(8.dp), "Try again", model::load)
        }
        if (playlist == null) {
            if (state.error == null) LoadingView()
            return@Column
        }
        val tracks = state.tracks
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button({ actions.play(tracks, false) }, enabled = tracks.isNotEmpty()) { Text("Play") }
            OutlinedButton({ actions.play(tracks, true) }, enabled = tracks.isNotEmpty()) { Text("Shuffle") }
        }
        if (tracks.isEmpty()) MessageView("This playlist is empty. Add songs from their menu.")
        LazyColumn(Modifier.fillMaxSize()) {
            itemsIndexed(tracks, key = { _, t -> t.recordingMbid }) { index, track ->
                val edits = buildList {
                    if (index > 0) add(MenuAction("Move up") { model.move(track, index - 1) })
                    if (index < tracks.lastIndex) add(MenuAction("Move down") { model.move(track, index + 1) })
                    add(MenuAction("Remove from playlist") { model.remove(track) })
                }
                TrackRow(track, edits) { tracks to index }
            }
        }
    }
    if (renaming && playlist != null) {
        NameDialog("Rename playlist", playlist.name, onDone = {
            renaming = false
            model.rename(it)
        }, onDismiss = { renaming = false })
    }
    if (deleting) {
        AlertDialog(
            onDismissRequest = { deleting = false },
            title = { Text("Delete this playlist?") },
            text = { Text("Your music files stay where they are.") },
            confirmButton = {
                TextButton({
                    deleting = false
                    model.delete(nav::back)
                }) { Text("Delete") }
            },
            dismissButton = { TextButton({ deleting = false }) { Text("Cancel") } },
        )
    }
}
