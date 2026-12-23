package io.github.jrayala_livecode.p2plibrary.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.jrayala_livecode.p2plibrary.R
import io.github.jrayala_livecode.p2plibrary.playback.PlayerController
import io.github.jrayala_livecode.p2plibrary.playback.PlayerState
import io.github.jrayala_livecode.p2plibrary.playback.Repeat
import io.github.jrayala_livecode.p2plibrary.playback.Resolving
import io.github.jrayala_livecode.p2plibrary.playback.percent
import io.github.jrayala_livecode.p2plibrary.ui.common.ActionIcon
import io.github.jrayala_livecode.p2plibrary.ui.common.Cover
import io.github.jrayala_livecode.p2plibrary.ui.common.MessageView
import io.github.jrayala_livecode.p2plibrary.ui.common.ScreenHeader
import io.github.jrayala_livecode.p2plibrary.ui.common.SectionTitle
import io.github.jrayala_livecode.p2plibrary.ui.common.durationText

@Composable
fun NowPlayingScreen(
    state: PlayerState,
    resolving: Resolving?,
    player: PlayerController,
    onBack: () -> Unit,
    /** Null when the server cannot stop a download. */
    onStop: (() -> Unit)?,
    extra: @Composable () -> Unit = {},
) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Now playing", onBack)
        val track = state.track
        if (track == null) {
            MessageView("Nothing is playing. Pick a song to start.")
            return@Column
        }
        LazyColumn(Modifier.fillMaxSize()) {
            item {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Cover(track.coverUrl, 240.dp)
                    Text(track.title, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        nowLine(state, resolving),
                        color = if (state.error != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                    if (resolving != null) Fetching(resolving, onStop)
                    Seek(state, player)
                    Transport(state, player)
                    extra()
                }
            }
            item { SectionTitle("Queue") }
            queueItems(state, player)
        }
    }
}

@Composable
private fun Fetching(resolving: Resolving, onStop: (() -> Unit)?) {
    if (resolving.status == "downloading" && resolving.progress != null) {
        LinearProgressIndicator(
            progress = { percent(resolving.progress) / 100f },
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Download progress" },
        )
    } else {
        LinearProgressIndicator(Modifier.fillMaxWidth())
    }
    if (onStop != null && resolving.jobId != null) OutlinedButton(onStop) { Text("Stop looking") }
}

@Composable
private fun Seek(state: PlayerState, player: PlayerController) {
    var dragged by remember { mutableStateOf<Float?>(null) }
    val duration = state.durationMs.coerceAtLeast(1).toFloat()
    Slider(
        value = dragged ?: state.positionMs.toFloat().coerceIn(0f, duration),
        onValueChange = { dragged = it },
        onValueChangeFinished = {
            dragged?.let { player.seekTo(it.toLong()) }
            dragged = null
        },
        valueRange = 0f..duration,
        modifier = Modifier.semantics { contentDescription = "Position in song" },
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(durationText((state.positionMs / 1000).toInt()).ifEmpty { "0:00" })
        Text(durationText((state.durationMs / 1000).toInt()))
    }
}

@Composable
private fun Transport(state: PlayerState, player: PlayerController) {
    val on = MaterialTheme.colorScheme.primary
    val off = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.material3.IconButton(player::toggleShuffle) {
            Icon(
                painterResource(R.drawable.ic_shuffle),
                if (state.shuffle) "Shuffle on" else "Shuffle off",
                tint = if (state.shuffle) on else off,
            )
        }
        ActionIcon(R.drawable.ic_previous, "Previous song", player::previous)
        FilledIconButton(player::playPause, Modifier.size(64.dp)) {
            Icon(
                painterResource(if (state.playing) R.drawable.ic_pause else R.drawable.ic_play),
                if (state.playing) "Pause" else "Play",
            )
        }
        ActionIcon(R.drawable.ic_next, "Next song", player::next)
        androidx.compose.material3.IconButton(player::cycleRepeat) {
            Icon(
                painterResource(if (state.repeat == Repeat.ONE) R.drawable.ic_repeat_one else R.drawable.ic_repeat),
                when (state.repeat) {
                    Repeat.OFF -> "Repeat off"
                    Repeat.ALL -> "Repeat all"
                    Repeat.ONE -> "Repeat one song"
                },
                tint = if (state.repeat == Repeat.OFF) off else on,
            )
        }
    }
}
