package io.github.jrayala_livecode.p2plibrary.ui.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.jrayala_livecode.p2plibrary.R
import io.github.jrayala_livecode.p2plibrary.playback.PlayerController
import io.github.jrayala_livecode.p2plibrary.playback.PlayerState
import io.github.jrayala_livecode.p2plibrary.ui.common.ActionIcon
import io.github.jrayala_livecode.p2plibrary.ui.common.Cover
import io.github.jrayala_livecode.p2plibrary.ui.common.MediaRow

fun LazyListScope.queueItems(state: PlayerState, player: PlayerController) {
    itemsIndexed(state.queue) { position, entry ->
        val current = entry.index == state.currentIndex
        MediaRow(
            title = entry.track.title,
            subtitle = if (current) "Playing now · ${entry.track.artistName}" else entry.track.artistName,
            modifier = Modifier.clickable(onClickLabel = "Play ${entry.track.title}") { player.jumpTo(entry.index) },
            leading = {
                if (current) {
                    Text("▶", color = MaterialTheme.colorScheme.primary)
                } else {
                    Cover(entry.track.coverUrl, 40.dp)
                }
            },
            trailing = {
                // With shuffle on the order is the shuffle's, so there is nothing to drag around.
                if (!state.shuffle) {
                    if (position > 0) {
                        ActionIcon(R.drawable.ic_up, "Move ${entry.track.title} up", {
                            player.move(entry.index, entry.index - 1)
                        })
                    }
                    if (position < state.queue.lastIndex) {
                        ActionIcon(R.drawable.ic_down, "Move ${entry.track.title} down", {
                            player.move(entry.index, entry.index + 1)
                        })
                    }
                }
                ActionIcon(R.drawable.ic_close, "Remove ${entry.track.title} from queue", {
                    player.remove(entry.index)
                })
            },
        )
    }
}
