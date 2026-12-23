package io.github.jrayala_livecode.p2plibrary.playback

import io.github.jrayala_livecode.p2plibrary.api.TrackItem
import kotlinx.coroutines.flow.StateFlow

enum class Repeat { OFF, ALL, ONE }

/** A queue row: [index] is the player's own position for it. */
data class QueueEntry(val index: Int, val track: TrackItem)

data class PlayerState(
    val track: TrackItem? = null,
    val currentIndex: Int = 0,
    val playing: Boolean = false,
    val buffering: Boolean = false,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val shuffle: Boolean = false,
    val repeat: Repeat = Repeat.OFF,
    /** In the order the songs will play. */
    val queue: List<QueueEntry> = emptyList(),
    val error: String? = null,
)

/** What screens may ask of playback. */
interface PlayerController {
    val state: StateFlow<PlayerState>

    fun play(tracks: List<TrackItem>, start: Int = 0, shuffle: Boolean = false)
    fun playPause()
    fun next()
    fun previous()
    fun seekTo(positionMs: Long)
    fun toggleShuffle()
    fun cycleRepeat()
    fun playNext(tracks: List<TrackItem>)
    fun addToQueue(tracks: List<TrackItem>)
    fun jumpTo(index: Int)
    fun remove(index: Int)
    fun move(from: Int, to: Int)
}
