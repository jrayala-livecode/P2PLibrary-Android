package io.github.jrayala_livecode.p2plibrary.ui.playlists

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.jrayala_livecode.p2plibrary.api.PlaylistApi
import io.github.jrayala_livecode.p2plibrary.api.PlaylistName
import io.github.jrayala_livecode.p2plibrary.ui.common.Cover
import io.github.jrayala_livecode.p2plibrary.ui.common.LoadViewModel
import io.github.jrayala_livecode.p2plibrary.ui.common.Loaded
import io.github.jrayala_livecode.p2plibrary.ui.common.MediaRow
import io.github.jrayala_livecode.p2plibrary.ui.nav.Navigator
import kotlinx.coroutines.launch

@Composable
fun PlaylistsTab(api: PlaylistApi, nav: Navigator) {
    val model = viewModel(key = "playlists") { LoadViewModel { api.playlists() } }
    val scope = rememberCoroutineScope()
    var creating by remember { mutableStateOf(false) }
    LifecycleResumeEffect(model) {
        model.load()
        onPauseOrDispose {}
    }
    Column(Modifier.fillMaxSize()) {
        OutlinedButton({ creating = true }, Modifier.padding(16.dp)) { Text("New playlist") }
        Loaded(model) { playlists ->
            if (playlists.isEmpty()) Text("No playlists yet.", Modifier.padding(16.dp))
            LazyColumn(Modifier.fillMaxSize()) {
                items(playlists, key = { it.id }) {
                    MediaRow(
                        title = it.name,
                        subtitle = if (it.trackCount == 1) "1 song" else "${it.trackCount} songs",
                        modifier = Modifier.clickable(onClickLabel = "Open playlist") { nav.playlist(it.id) },
                        leading = { Cover(it.coverUrl, 48.dp) },
                    )
                }
            }
        }
    }
    if (creating) {
        NameDialog("New playlist", "", onDone = { name ->
            creating = false
            scope.launch {
                runCatching { api.create(PlaylistName(name)) }
                model.load()
            }
        }, onDismiss = { creating = false })
    }
}
