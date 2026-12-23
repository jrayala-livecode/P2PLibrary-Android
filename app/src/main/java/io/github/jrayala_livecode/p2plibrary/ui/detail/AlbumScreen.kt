package io.github.jrayala_livecode.p2plibrary.ui.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.jrayala_livecode.p2plibrary.api.AlbumDetail
import io.github.jrayala_livecode.p2plibrary.api.CatalogApi
import io.github.jrayala_livecode.p2plibrary.api.DiscoveryApi
import io.github.jrayala_livecode.p2plibrary.api.Related
import io.github.jrayala_livecode.p2plibrary.ui.common.relatedShelves
import io.github.jrayala_livecode.p2plibrary.api.LibraryApi
import io.github.jrayala_livecode.p2plibrary.ui.common.Cover
import io.github.jrayala_livecode.p2plibrary.ui.common.LoadViewModel
import io.github.jrayala_livecode.p2plibrary.ui.common.Loaded
import io.github.jrayala_livecode.p2plibrary.ui.common.ScreenHeader
import io.github.jrayala_livecode.p2plibrary.ui.common.SectionTitle
import io.github.jrayala_livecode.p2plibrary.ui.common.TrackRow
import io.github.jrayala_livecode.p2plibrary.ui.nav.Navigator

private fun incompleteText(reason: String?): String? = when (reason) {
    "busy" -> "The music catalog is busy, so only the songs you have are listed."
    "unknown" -> "This album is not in the music catalog. Showing the songs you have."
    "untagged" -> "These files lack album details. Showing the songs you have."
    "loading" -> "Showing the songs you have."
    else -> null
}

@Composable
fun AlbumScreen(
    library: LibraryApi,
    catalog: CatalogApi,
    discovery: DiscoveryApi,
    nav: Navigator, key: String,
    kind: String,
) {
    val model = viewModel {
        LoadViewModel {
            if (kind == "release-group") catalog.release(key, kind) else library.album(key)
        }
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Album", nav::back)
        Loaded(model) { album ->
            val related = rememberRelated {
                val release = album.releaseMbid
                if (release != null) discovery.releaseRelated(release) else discovery.libraryAlbumRelated(album.key)
            }
            AlbumBody(album, related, nav, model::load)
        }
    }
}

@Composable
private fun AlbumBody(album: AlbumDetail, related: Related, nav: Navigator, reload: () -> Unit) {
    val all = album.tracks + album.extraTracks
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Cover(album.coverUrl, 200.dp)
                Text(album.title, style = MaterialTheme.typography.headlineSmall)
                Text(
                    album.artistName,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable(onClickLabel = "Open artist") { nav.artist(album.artistMbid, album.artistName) }
                        .padding(8.dp),
                )
                val owned = album.trackCount?.let { "${album.ownedCount} of $it songs in your library" }
                Text(
                    listOfNotNull(album.year, owned).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                )
                incompleteText(album.incompleteReason)?.let {
                    Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                AlbumButtons(album, reload)
            }
        }
        itemsIndexed(album.tracks) { index, track -> TrackRow(track) { all to index } }
        if (album.extraTracks.isNotEmpty()) {
            item { SectionTitle("Also in your files") }
            itemsIndexed(album.extraTracks) { index, track ->
                TrackRow(track) { all to album.tracks.size + index }
            }
        }
        relatedShelves(related, nav)
    }
}
