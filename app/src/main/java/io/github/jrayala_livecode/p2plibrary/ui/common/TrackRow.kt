package io.github.jrayala_livecode.p2plibrary.ui.common

import androidx.compose.foundation.clickable
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.jrayala_livecode.p2plibrary.R
import io.github.jrayala_livecode.p2plibrary.api.TrackItem

data class MenuAction(val label: String, val run: () -> Unit)

/** What can be done with a song; provided once by the app shell. */
interface TrackActions {
    fun open(tracks: List<TrackItem>, index: Int)
    fun menu(track: TrackItem): List<MenuAction>
    fun play(tracks: List<TrackItem>, shuffle: Boolean) {}
}

private object NoActions : TrackActions {
    override fun open(tracks: List<TrackItem>, index: Int) {}
    override fun menu(track: TrackItem) = emptyList<MenuAction>()
}

val LocalTrackActions = staticCompositionLocalOf<TrackActions> { NoActions }

@Composable
fun OverflowMenu(label: String, actions: () -> List<MenuAction>) {
    var open by remember { mutableStateOf(false) }
    ActionIcon(R.drawable.ic_more, label, { open = true })
    DropdownMenu(open, { open = false }) {
        if (open) {
            actions().forEach { action ->
                DropdownMenuItem({ Text(action.label) }, {
                    open = false
                    action.run()
                })
            }
        }
    }
}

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
            OverflowMenu("More options for ${track.title}") { actions.menu(track) }
        },
    )
}
