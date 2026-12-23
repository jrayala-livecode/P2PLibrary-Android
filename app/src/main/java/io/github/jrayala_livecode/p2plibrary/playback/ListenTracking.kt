package io.github.jrayala_livecode.p2plibrary.playback

import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TICK_MS = 1_000L

/** Feeds a [ListenReporter] from the player. */
fun CoroutineScope.trackListening(player: Player, reporter: ListenReporter) {
    player.addListener(object : Player.Listener {
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            // Editing the queue around the current song does not restart it.
            if (reason != Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED) reporter.reset()
        }

        override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) {
            val id = player.currentMediaItem?.mediaId
            if (id != lastId) {
                lastId = id
                reporter.reset()
            }
        }

        private var lastId: String? = null
    })
    launch {
        while (true) {
            delay(TICK_MS)
            val item = player.currentMediaItem ?: continue
            if (player.isPlaying) {
                reporter.heard(item.toTrack(), player.currentPosition, player.duration.coerceAtLeast(0), TICK_MS)
            }
        }
    }
}
