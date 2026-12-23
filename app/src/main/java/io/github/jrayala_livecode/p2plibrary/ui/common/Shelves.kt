package io.github.jrayala_livecode.p2plibrary.ui.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.jrayala_livecode.p2plibrary.api.AlbumItem
import io.github.jrayala_livecode.p2plibrary.api.ArtistItem
import io.github.jrayala_livecode.p2plibrary.api.Related
import io.github.jrayala_livecode.p2plibrary.ui.nav.Navigator

@Composable
fun Card(title: String, subtitle: String?, cover: String?, round: Boolean = false, onClick: () -> Unit) {
    Column(Modifier.width(132.dp).clickable(onClickLabel = "Open $title", onClick = onClick)) {
        if (round) Cover(cover, 132.dp, shape = CircleShape) else Cover(cover, 132.dp)
        Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
        subtitle?.let {
            Text(
                it,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun <T> Shelf(items: List<T>, card: @Composable (T) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items) { card(it) }
    }
}

fun LazyListScope.albumShelf(title: String, albums: List<AlbumItem>, nav: Navigator) {
    if (albums.isEmpty()) return
    item { SectionTitle(title) }
    item { Shelf(albums) { Card(it.title, it.artistName, it.coverUrl) { nav.album(it) } } }
}

fun LazyListScope.artistShelf(title: String, artists: List<ArtistItem>, nav: Navigator) {
    if (artists.isEmpty()) return
    item { SectionTitle(title) }
    item { Shelf(artists) { Card(it.name, null, it.imageUrl, round = true) { nav.artist(it) } } }
}

fun LazyListScope.relatedShelves(related: Related, nav: Navigator) {
    if (related.tracks.isNotEmpty()) item { SectionTitle("Similar songs") }
    itemsIndexed(related.tracks) { index, track -> TrackRow(track) { related.tracks to index } }
    albumShelf("Related albums", related.albums, nav)
    artistShelf("Similar artists", related.artists, nav)
}
