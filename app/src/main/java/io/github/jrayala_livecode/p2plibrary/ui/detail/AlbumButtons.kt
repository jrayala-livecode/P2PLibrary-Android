package io.github.jrayala_livecode.p2plibrary.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import io.github.jrayala_livecode.p2plibrary.api.AlbumDetail
import io.github.jrayala_livecode.p2plibrary.ui.common.LocalTrackActions

/** Actions under the album header. */
@Composable
@Suppress("UNUSED_PARAMETER")
fun AlbumButtons(album: AlbumDetail, reload: () -> Unit) {
    val actions = LocalTrackActions.current
    val tracks = album.tracks + album.extraTracks
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button({ actions.play(tracks, shuffle = false) }, enabled = tracks.isNotEmpty()) { Text("Play") }
        OutlinedButton({ actions.play(tracks, shuffle = true) }, enabled = tracks.isNotEmpty()) { Text("Shuffle") }
    }
}
