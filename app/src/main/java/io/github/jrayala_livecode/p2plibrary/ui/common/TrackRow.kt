package io.github.jrayala_livecode.p2plibrary.ui.common

import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.jrayala_livecode.p2plibrary.api.TrackItem

/** What tapping a song does; provided once by the app shell. */
fun interface TrackActions {
    fun open(tracks: List<TrackItem>, index: Int)
}

val LocalTrackActions = staticCompositionLocalOf { TrackActions { _, _ -> } }

/** [context] supplies the songs around this one, so playing continues down the list. */
@Composable
fun TrackRow(track: TrackItem, context: () -> Pair<List<TrackItem>, Int>) {
    val actions = LocalTrackActions.current
    MediaRow(
        title = track.title,
        subtitle = trackSubtitle(track),
        dimmed = !track.owned,
        modifier = Modifier.clickable(onClickLabel = "Play ${track.title}") {
            val (tracks, index) = context()
            actions.open(tracks, index)
        },
        leading = { Cover(track.coverUrl, 48.dp) },
        trailing = {
            Text(durationText(track.durationSec), style = MaterialTheme.typography.bodySmall)
        },
    )
}
