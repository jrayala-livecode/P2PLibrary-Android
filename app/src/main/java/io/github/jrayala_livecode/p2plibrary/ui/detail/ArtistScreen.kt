package io.github.jrayala_livecode.p2plibrary.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.TextButton
import io.github.jrayala_livecode.p2plibrary.api.ArtistDetail
import io.github.jrayala_livecode.p2plibrary.api.CatalogApi
import io.github.jrayala_livecode.p2plibrary.api.DiscoveryApi
import io.github.jrayala_livecode.p2plibrary.api.Related
import io.github.jrayala_livecode.p2plibrary.ui.common.relatedShelves
import io.github.jrayala_livecode.p2plibrary.api.LibraryApi
import io.github.jrayala_livecode.p2plibrary.ui.common.AlbumRow
import io.github.jrayala_livecode.p2plibrary.ui.common.ArtistRow
import io.github.jrayala_livecode.p2plibrary.ui.common.Cover
import io.github.jrayala_livecode.p2plibrary.ui.common.LoadViewModel
import io.github.jrayala_livecode.p2plibrary.ui.common.Loaded
import io.github.jrayala_livecode.p2plibrary.ui.common.PagedColumn
import io.github.jrayala_livecode.p2plibrary.ui.common.PagedViewModel
import io.github.jrayala_livecode.p2plibrary.ui.common.ScreenHeader
import io.github.jrayala_livecode.p2plibrary.ui.common.SectionTitle
import io.github.jrayala_livecode.p2plibrary.ui.common.TrackRow
import io.github.jrayala_livecode.p2plibrary.ui.nav.Navigator

@Composable
fun ArtistScreen(catalog: CatalogApi, discovery: DiscoveryApi, nav: Navigator, mbid: String) {
    val model = viewModel { LoadViewModel { catalog.artist(mbid) } }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Artist", nav::back)
        Loaded(model) { ArtistBody(it, rememberRelated { discovery.artistRelated(mbid) }, nav) }
    }
}

@Composable
private fun ArtistBody(artist: ArtistDetail, related: Related, nav: Navigator) {
    var fullBio by rememberSaveable { mutableStateOf(false) }
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Cover(artist.imageUrl, 160.dp, shape = CircleShape)
                Text(artist.name, style = MaterialTheme.typography.headlineSmall)
                artist.bio?.let { bio ->
                    Text(
                        bio.text,
                        maxLines = if (fullBio) Int.MAX_VALUE else 4,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    TextButton({ fullBio = !fullBio }) { Text(if (fullBio) "Show less" else "Read more") }
                }
            }
        }
        item { SectionTitle("Top songs") }
        if (artist.topTracks.isEmpty()) {
            item {
                Text(
                    if (artist.topTracksUnavailable) "Top songs are unavailable right now." else "No songs listed.",
                    Modifier.padding(horizontal = 16.dp),
                )
            }
        }
        itemsIndexed(artist.topTracks) { index, track -> TrackRow(track) { artist.topTracks to index } }
        if (artist.albums.isNotEmpty()) item { SectionTitle("Albums and singles") }
        items(artist.albums) { album -> AlbumRow(album) { nav.album(album) } }
        if (artist.suggestedArtists.isNotEmpty()) item { SectionTitle("Fans also like") }
        items(artist.suggestedArtists) { other -> ArtistRow(other) { nav.artist(other) } }
        relatedShelves(related, nav)
    }
}

/** For artists the catalog has no id for: the songs of theirs that you own. */
@Composable
fun ArtistSongsScreen(library: LibraryApi, nav: Navigator, name: String) {
    val model = viewModel {
        PagedViewModel(100) { q -> { o, l -> library.tracks(o, l, "album", q) } }
    }
    val list = remember(name) { model.list(name) }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(name, nav::back)
        PagedColumn(list, "No songs found for $name.") { index, track -> TrackRow(track) { list.run(index) } }
    }
}
