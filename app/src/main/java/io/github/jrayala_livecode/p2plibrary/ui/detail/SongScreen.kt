package io.github.jrayala_livecode.p2plibrary.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.jrayala_livecode.p2plibrary.api.CatalogApi
import io.github.jrayala_livecode.p2plibrary.api.RecordingDetail
import io.github.jrayala_livecode.p2plibrary.api.Related
import io.github.jrayala_livecode.p2plibrary.ui.common.relatedShelves
import io.github.jrayala_livecode.p2plibrary.ui.common.Cover
import io.github.jrayala_livecode.p2plibrary.ui.common.LoadViewModel
import io.github.jrayala_livecode.p2plibrary.ui.common.Loaded
import io.github.jrayala_livecode.p2plibrary.ui.common.ScreenHeader
import io.github.jrayala_livecode.p2plibrary.ui.common.TrackRow
import io.github.jrayala_livecode.p2plibrary.ui.nav.Navigator

@Composable
fun SongScreen(catalog: CatalogApi, nav: Navigator, mbid: String) {
    val model = viewModel { LoadViewModel { catalog.recording(mbid) } }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Song", nav::back)
        Loaded(model) { SongBody(it, nav) }
    }
}

@Composable
private fun SongBody(detail: RecordingDetail, nav: Navigator) {
    val track = detail.track
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Cover(track.coverUrl, 200.dp)
                Text(track.title, style = MaterialTheme.typography.headlineSmall)
                Text(listOfNotNull(track.artistName, track.albumTitle).joinToString(" · "))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton({ nav.artist(track.artistMbid, track.artistName) }) { Text("Artist") }
                    track.releaseMbid?.let { release ->
                        OutlinedButton({ nav.album(release, "release") }) { Text("Album") }
                    }
                }
            }
        }
        item { TrackRow(track) { listOf(track) to 0 } }
        relatedShelves(Related(detail.artists, detail.albums, detail.tracks), nav)
    }
}
