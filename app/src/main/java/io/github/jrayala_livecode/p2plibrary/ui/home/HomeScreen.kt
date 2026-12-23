package io.github.jrayala_livecode.p2plibrary.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.jrayala_livecode.p2plibrary.R
import io.github.jrayala_livecode.p2plibrary.api.DiscoveryApi
import io.github.jrayala_livecode.p2plibrary.api.Home
import io.github.jrayala_livecode.p2plibrary.ui.common.ActionIcon
import io.github.jrayala_livecode.p2plibrary.ui.common.LoadViewModel
import io.github.jrayala_livecode.p2plibrary.ui.common.Loaded
import io.github.jrayala_livecode.p2plibrary.ui.common.MessageView
import io.github.jrayala_livecode.p2plibrary.ui.common.ScreenHeader
import io.github.jrayala_livecode.p2plibrary.ui.common.SectionTitle
import io.github.jrayala_livecode.p2plibrary.ui.common.TrackRow
import io.github.jrayala_livecode.p2plibrary.ui.common.albumShelf
import io.github.jrayala_livecode.p2plibrary.ui.nav.Navigator

@Composable
fun HomeScreen(api: DiscoveryApi, nav: Navigator) {
    val model = viewModel { LoadViewModel { api.home() } }
    LifecycleResumeEffect(model) {
        model.load()
        onPauseOrDispose {}
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Home") { ActionIcon(R.drawable.ic_server, "Server settings", nav::settings) }
        Loaded(model) { HomeBody(it, nav) }
    }
}

@Composable
private fun HomeBody(home: Home, nav: Navigator) {
    if (home.listenAgain.isEmpty() && home.recentTracks.isEmpty() && home.playlists.isEmpty()) {
        MessageView("Your library is empty. Search for a song to get started.", action = "Search") { nav.search() }
        return
    }
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            val c = home.counts
            Text("${c.tracks} songs · ${c.albums} albums · ${c.artists} artists", Modifier.padding(horizontal = 16.dp))
        }
        homeLinks(home, nav)
        if (home.listenAgain.isNotEmpty()) item { SectionTitle("Listen again") }
        itemsIndexed(home.listenAgain.take(6)) { index, track -> TrackRow(track) { home.listenAgain to index } }
        albumShelf("Recently added albums", home.recentAlbums, nav)
        if (home.recentTracks.isNotEmpty()) item { SectionTitle("Recently added songs") }
        itemsIndexed(home.recentTracks) { index, track -> TrackRow(track) { home.recentTracks to index } }
        item { TextButton({ nav.search() }, Modifier.padding(16.dp)) { Text("Search for more music") } }
    }
}
