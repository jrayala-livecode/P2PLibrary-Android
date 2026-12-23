package io.github.jrayala_livecode.p2plibrary.ui.library

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.jrayala_livecode.p2plibrary.R
import io.github.jrayala_livecode.p2plibrary.api.LibraryApi
import io.github.jrayala_livecode.p2plibrary.api.PlaylistApi
import io.github.jrayala_livecode.p2plibrary.ui.playlists.PlaylistsTab
import io.github.jrayala_livecode.p2plibrary.ui.common.ActionIcon
import io.github.jrayala_livecode.p2plibrary.ui.common.AlbumRow
import io.github.jrayala_livecode.p2plibrary.ui.common.ArtistRow
import io.github.jrayala_livecode.p2plibrary.ui.common.Chips
import io.github.jrayala_livecode.p2plibrary.ui.common.PagedColumn
import io.github.jrayala_livecode.p2plibrary.ui.common.PagedViewModel
import io.github.jrayala_livecode.p2plibrary.ui.common.ScreenHeader
import io.github.jrayala_livecode.p2plibrary.ui.common.TrackRow
import io.github.jrayala_livecode.p2plibrary.ui.nav.Navigator

private enum class Tab(val label: String) { SONGS("Songs"), ALBUMS("Albums"), ARTISTS("Artists"), PLAYLISTS("Playlists") }

private val TRACK_SORTS = listOf("added" to "Recently added", "title" to "Title", "artist" to "Artist")
private const val PAGE = 100

@Composable
fun LibraryScreen(api: LibraryApi, playlists: PlaylistApi, nav: Navigator) {
    var tab by rememberSaveable { mutableStateOf(Tab.SONGS) }
    var filter by rememberSaveable { mutableStateOf("") }
    var sort by rememberSaveable { mutableStateOf("added") }
    val tabs = rememberSaveableStateHolder()
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Library") {
            ActionIcon(R.drawable.ic_download, "Downloads", nav::downloads)
            ActionIcon(R.drawable.ic_server, "Server settings", nav::settings)
        }
        PrimaryTabRow(tab.ordinal) {
            Tab.entries.forEach { Tab(it == tab, { tab = it }, text = { Text(it.label) }) }
        }
        if (tab != Tab.PLAYLISTS) {
            OutlinedTextField(
                filter,
                { filter = it },
                label = { Text("Filter library") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }
        if (tab == Tab.SONGS || tab == Tab.ALBUMS) Chips(TRACK_SORTS, sort) { sort = it }
        tabs.SaveableStateProvider(tab) {
            val q = filter.trim().ifEmpty { null }
            when (tab) {
                Tab.SONGS -> Songs(api, q, sort)
                Tab.ALBUMS -> Albums(api, q, sort, nav)
                Tab.ARTISTS -> Artists(api, q, nav)
                Tab.PLAYLISTS -> PlaylistsTab(playlists, nav)
            }
        }
    }
}

private fun empty(q: String?) = if (q == null) "Your library is empty." else "Nothing matches “$q”."

@Composable
private fun Songs(api: LibraryApi, q: String?, sort: String) {
    val model = viewModel(key = "songs") {
        PagedViewModel(PAGE) { key ->
            val (order, text) = key.split('\n', limit = 2);
            { offset, limit -> api.tracks(offset, limit, order, text.ifEmpty { null }) }
        }
    }
    val key = "$sort\n${q.orEmpty()}"
    val list = remember(key) { model.list(key) }
    PagedColumn(list, empty(q)) { index, track -> TrackRow(track) { list.run(index) } }
}

@Composable
private fun Albums(api: LibraryApi, q: String?, sort: String, nav: Navigator) {
    val model = viewModel(key = "albums") {
        PagedViewModel(PAGE) { key ->
            val (order, text) = key.split('\n', limit = 2);
            { offset, limit -> api.albums(offset, limit, order, text.ifEmpty { null }) }
        }
    }
    val key = "$sort\n${q.orEmpty()}"
    val list = remember(key) { model.list(key) }
    PagedColumn(list, empty(q)) { _, album -> AlbumRow(album) { nav.album(album) } }
}

@Composable
private fun Artists(api: LibraryApi, q: String?, nav: Navigator) {
    val model = viewModel(key = "artists") {
        PagedViewModel(PAGE) { text -> { offset, limit -> api.artists(offset, limit, text.ifEmpty { null }) } }
    }
    ArtistList(api, model, q, empty(q), nav)
}
