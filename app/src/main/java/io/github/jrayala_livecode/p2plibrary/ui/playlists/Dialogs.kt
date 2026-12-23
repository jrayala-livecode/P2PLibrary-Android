package io.github.jrayala_livecode.p2plibrary.ui.playlists

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.jrayala_livecode.p2plibrary.api.PlaylistApi
import io.github.jrayala_livecode.p2plibrary.api.PlaylistSummary

@Composable
fun NameDialog(title: String, initial: String, onDone: (String) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { OutlinedTextField(name, { name = it }, label = { Text("Playlist name") }, singleLine = true) },
        confirmButton = {
            TextButton({ onDone(name.trim()) }, enabled = name.isNotBlank()) { Text("Save") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun PlaylistPicker(
    api: PlaylistApi,
    onPick: (PlaylistSummary) -> Unit,
    onNew: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var naming by rememberSaveable { mutableStateOf(false) }
    if (naming) return NameDialog("New playlist", "", onNew, onDismiss)
    val playlists by produceState<List<PlaylistSummary>?>(null) {
        value = runCatching { api.playlists() }.getOrDefault(emptyList())
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add to playlist") },
        text = {
            val all = playlists
            when {
                all == null -> Text("Loading…")
                all.isEmpty() -> Text("No playlists yet.")
                else -> LazyColumn(Modifier.heightIn(max = 320.dp)) {
                    items(all, key = { it.id }) {
                        Text(it.name, Modifier.fillMaxWidth().clickable { onPick(it) }.padding(vertical = 14.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton({ naming = true }) { Text("New playlist") } },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } },
    )
}
