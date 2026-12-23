package io.github.jrayala_livecode.p2plibrary.ui.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.jrayala_livecode.p2plibrary.api.CatalogApi
import io.github.jrayala_livecode.p2plibrary.ui.common.AlbumRow
import io.github.jrayala_livecode.p2plibrary.ui.common.ArtistRow
import io.github.jrayala_livecode.p2plibrary.ui.common.Chips
import io.github.jrayala_livecode.p2plibrary.ui.common.MessageView
import io.github.jrayala_livecode.p2plibrary.ui.common.PagedColumn
import io.github.jrayala_livecode.p2plibrary.ui.common.PagedViewModel
import io.github.jrayala_livecode.p2plibrary.ui.common.ScreenHeader
import io.github.jrayala_livecode.p2plibrary.ui.common.TrackRow
import io.github.jrayala_livecode.p2plibrary.ui.nav.Navigator

private const val PAGE = 25

/** Searches only when asked: every query costs the server a MusicBrainz request. */
@Composable
fun SearchScreen(api: CatalogApi, nav: Navigator, initial: String) {
    var text by rememberSaveable { mutableStateOf(initial) }
    var query by rememberSaveable { mutableStateOf(initial) }
    var kind by rememberSaveable { mutableStateOf("songs") }
    val focus = LocalFocusManager.current
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Search")
        OutlinedTextField(
            text,
            { text = it },
            label = { Text("Songs, albums or artists") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                query = text.trim()
                focus.clearFocus()
            }),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )
        Chips(listOf("songs" to "Songs", "albums" to "Albums", "artists" to "Artists"), kind) { kind = it }
        if (query.isEmpty()) {
            MessageView("Type a name, then press search.")
        } else {
            Results(api, nav, kind, query)
        }
    }
}

@Composable
private fun Results(api: CatalogApi, nav: Navigator, kind: String, query: String) {
    val none = "No $kind found for “$query”."
    when (kind) {
        "songs" -> {
            val model = viewModel(key = "songs") {
                PagedViewModel(PAGE) { q -> { o, l -> api.searchSongs(q, o, l) } }
            }
            val list = remember(query) { model.list(query) }
            PagedColumn(list, none) { index, track -> TrackRow(track) { list.run(index) } }
        }
        "albums" -> {
            val model = viewModel(key = "albums") {
                PagedViewModel(PAGE) { q -> { o, l -> api.searchAlbums(q, o, l) } }
            }
            val list = remember(query) { model.list(query) }
            PagedColumn(list, none) { _, album -> AlbumRow(album) { nav.album(album) } }
        }
        else -> {
            val model = viewModel(key = "artists") {
                PagedViewModel(PAGE) { q -> { o, l -> api.searchArtists(q, o, l) } }
            }
            val list = remember(query) { model.list(query) }
            PagedColumn(list, none) { _, artist -> ArtistRow(artist) { nav.artist(artist) } }
        }
    }
}
