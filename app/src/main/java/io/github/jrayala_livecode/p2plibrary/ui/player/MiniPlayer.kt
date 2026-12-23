package io.github.jrayala_livecode.p2plibrary.ui.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.jrayala_livecode.p2plibrary.R
import io.github.jrayala_livecode.p2plibrary.playback.PlayerController
import io.github.jrayala_livecode.p2plibrary.playback.PlayerState
import io.github.jrayala_livecode.p2plibrary.playback.Resolving
import io.github.jrayala_livecode.p2plibrary.playback.statusText
import io.github.jrayala_livecode.p2plibrary.ui.common.ActionIcon
import io.github.jrayala_livecode.p2plibrary.ui.common.Cover
import io.github.jrayala_livecode.p2plibrary.ui.common.MediaRow

/** The line under a title: what is stopping the song, or who it is by. */
fun nowLine(state: PlayerState, resolving: Resolving?): String = when {
    state.error != null -> state.error
    resolving != null -> statusText(resolving.status, resolving.progress, resolving.error)
    else -> state.track?.artistName.orEmpty()
}

@Composable
fun MiniPlayer(state: PlayerState, resolving: Resolving?, player: PlayerController, onOpen: () -> Unit) {
    val track = state.track ?: return
    Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Column(Modifier.fillMaxWidth()) {
            if (resolving != null || state.buffering) LinearProgressIndicator(Modifier.fillMaxWidth())
            MediaRow(
                title = track.title,
                subtitle = nowLine(state, resolving),
                modifier = Modifier.clickable(onClickLabel = "Open player", onClick = onOpen),
                leading = { Cover(track.coverUrl, 44.dp) },
                trailing = {
                    ActionIcon(
                        if (state.playing) R.drawable.ic_pause else R.drawable.ic_play,
                        if (state.playing) "Pause" else "Play",
                        player::playPause,
                    )
                    ActionIcon(R.drawable.ic_next, "Next song", player::next)
                },
            )
        }
    }
}
