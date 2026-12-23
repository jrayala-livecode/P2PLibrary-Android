package io.github.jrayala_livecode.p2plibrary.ui.common

import androidx.compose.foundation.combinedClickable
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.jrayala_livecode.p2plibrary.R
import io.github.jrayala_livecode.p2plibrary.api.TrackItem
import io.github.jrayala_livecode.p2plibrary.ui.selection.LocalSelection

data class MenuAction(val label: String, val run: () -> Unit)

/** What can be done with a song; provided once by the app shell. */
interface TrackActions {
    fun open(tracks: List<TrackItem>, index: Int)
    fun menu(track: TrackItem): List<MenuAction>
    fun play(tracks: List<TrackItem>, shuffle: Boolean) {}
    fun downloadRelease(releaseMbid: String) {}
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

/**
 * Tap plays, long press starts picking several. [context] supplies the songs around this one,
 * so playing continues down the list.
 */
@Composable
fun TrackRow(
    track: TrackItem,
    extraMenu: List<MenuAction> = emptyList(),
    context: () -> Pair<List<TrackItem>, Int>,
) {
    val actions = LocalTrackActions.current
    val selection = LocalSelection.current
    val picking = selection.active
    MediaRow(
        title = track.title,
        subtitle = trackSubtitle(track),
        dimmed = !track.owned,
        modifier = Modifier
            .semantics { if (picking) selected = track in selection }
            .combinedClickable(
                onClickLabel = if (picking) "Select ${track.title}" else "Play ${track.title}",
                onLongClickLabel = "Select ${track.title}",
                onLongClick = { selection.toggle(track) },
                onClick = {
                    if (picking) {
                        selection.toggle(track)
                    } else {
                        val (tracks, index) = context()
                        actions.open(tracks, index)
                    }
                },
            ),
        leading = {
            if (picking) Checkbox(track in selection, null) else Cover(track.coverUrl, 48.dp)
        },
        trailing = {
            Text(durationText(track.durationSec), style = MaterialTheme.typography.bodySmall)
            if (!picking) OverflowMenu("More options for ${track.title}") { actions.menu(track) + extraMenu }
        },
    )
}
