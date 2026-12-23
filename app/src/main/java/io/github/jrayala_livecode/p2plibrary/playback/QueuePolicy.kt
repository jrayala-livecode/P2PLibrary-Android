package io.github.jrayala_livecode.p2plibrary.playback

import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

private const val MAX_FAILS_IN_A_ROW = 3

private fun PlaybackException.streamFailure(): StreamFailed? =
    generateSequence<Throwable>(this) { it.cause }.filterIsInstance<StreamFailed>().firstOrNull()

/** Plain words for why the current song will not play. */
fun playbackMessage(error: PlaybackException): String =
    error.streamFailure()?.message ?: "This song could not be played. Check the connection to your server."

/**
 * Keeps the queue moving: skips a song that cannot be fetched (giving up after a few in a
 * row) and keeps "play next" working while shuffled.
 */
class QueuePolicy(private val player: ExoPlayer) : Player.Listener {
    private var failsInARow = 0

    override fun onPlayerError(error: PlaybackException) {
        // Only a song-specific failure is worth skipping; a lost connection would fail them all.
        val failure = error.streamFailure() ?: return
        if (failure.code == null || failure.code == "cancelled") return
        if (++failsInARow < MAX_FAILS_IN_A_ROW && player.hasNextMediaItem()) {
            player.seekToNextMediaItem()
            player.prepare()
        }
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        if (playbackState == Player.STATE_READY) failsInARow = 0
    }

    override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
        if (shuffleModeEnabled && player.mediaItemCount > 0) {
            player.shuffleOrder = PlayOrder.startingAt(player::getCurrentMediaItemIndex, player.mediaItemCount)
        }
    }
}
