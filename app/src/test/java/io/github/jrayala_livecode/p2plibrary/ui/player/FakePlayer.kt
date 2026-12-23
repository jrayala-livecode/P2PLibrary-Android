package io.github.jrayala_livecode.p2plibrary.ui.player

import io.github.jrayala_livecode.p2plibrary.api.TrackItem
import io.github.jrayala_livecode.p2plibrary.playback.PlayerController
import io.github.jrayala_livecode.p2plibrary.playback.PlayerState
import kotlinx.coroutines.flow.MutableStateFlow

class FakePlayer(initial: PlayerState = PlayerState()) : PlayerController {
    override val state = MutableStateFlow(initial)
    val calls = mutableListOf<String>()

    private fun log(call: String) {
        calls += call
    }

    override fun play(tracks: List<TrackItem>, start: Int, shuffle: Boolean) =
        log("play ${tracks.map { it.recordingMbid }} $start $shuffle")

    override fun playPause() {
        log("playPause")
        state.value = state.value.copy(playing = !state.value.playing)
    }

    override fun next() = log("next")
    override fun previous() = log("previous")
    override fun seekTo(positionMs: Long) = log("seek $positionMs")
    override fun toggleShuffle() = log("shuffle")
    override fun cycleRepeat() = log("repeat")
    override fun playNext(tracks: List<TrackItem>) = log("playNext ${tracks.size}")
    override fun addToQueue(tracks: List<TrackItem>) = log("add ${tracks.size}")
    override fun jumpTo(index: Int) = log("jump $index")
    override fun remove(index: Int) = log("remove $index")
    override fun move(from: Int, to: Int) = log("move $from $to")
}
