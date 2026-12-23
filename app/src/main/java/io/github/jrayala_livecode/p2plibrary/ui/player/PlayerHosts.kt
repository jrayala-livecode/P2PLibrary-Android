package io.github.jrayala_livecode.p2plibrary.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.jrayala_livecode.p2plibrary.playback.JobCanceller
import io.github.jrayala_livecode.p2plibrary.playback.PlayerController
import io.github.jrayala_livecode.p2plibrary.playback.ResolveBoard
import kotlinx.coroutines.launch

/** What the player screens need from the app. */
data class PlayerDeps(val player: PlayerController, val board: ResolveBoard)

@Composable
fun MiniPlayerHost(deps: PlayerDeps, onOpen: () -> Unit) {
    val state by deps.player.state.collectAsStateWithLifecycle()
    val resolving by deps.board.states.collectAsStateWithLifecycle()
    MiniPlayer(state, resolving[state.track?.recordingMbid], deps.player, onOpen)
}

@Composable
fun NowPlayingHost(
    deps: PlayerDeps,
    canceller: JobCanceller,
    onBack: () -> Unit,
    extra: @Composable () -> Unit = {},
) {
    val state by deps.player.state.collectAsStateWithLifecycle()
    val states by deps.board.states.collectAsStateWithLifecycle()
    val resolving = states[state.track?.recordingMbid]
    val scope = rememberCoroutineScope()
    // Asked only while something is downloading.
    val canStop by produceState(false, resolving?.jobId != null) {
        if (resolving?.jobId != null) value = canceller.isSupported()
    }
    val stop: () -> Unit = {
        resolving?.jobId?.let { scope.launch { canceller.cancel(it) } }
    }
    NowPlayingScreen(state, resolving, deps.player, onBack, stop.takeIf { canStop }, extra)
}
