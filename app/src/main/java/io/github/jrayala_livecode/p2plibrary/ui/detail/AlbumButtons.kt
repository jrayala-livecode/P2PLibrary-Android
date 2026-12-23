package io.github.jrayala_livecode.p2plibrary.ui.detail

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.Modifier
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
fun AlbumButtons(album: AlbumDetail) {
    val actions = LocalTrackActions.current
    val tracks = album.tracks + album.extraTracks
    // Scrolls rather than clips on narrow screens.
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button({ actions.play(tracks, shuffle = false) }, enabled = tracks.isNotEmpty()) { Text("Play") }
        OutlinedButton({ actions.play(tracks, shuffle = true) }, enabled = tracks.isNotEmpty()) { Text("Shuffle") }
        val release = album.releaseMbid
        if (release != null && album.tracks.any { it.availability == "missing" || it.availability == "failed" }) {
            OutlinedButton({ actions.downloadRelease(release) }) { Text("Download missing") }
        }
    }
}
