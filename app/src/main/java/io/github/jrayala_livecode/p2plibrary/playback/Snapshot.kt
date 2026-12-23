package io.github.jrayala_livecode.p2plibrary.playback

import androidx.media3.common.C
import androidx.media3.common.Player

private fun Player.queueInPlayOrder(): List<QueueEntry> {
    val timeline = currentTimeline
    if (timeline.isEmpty) return emptyList()
    val shuffled = shuffleModeEnabled
    return generateSequence(timeline.getFirstWindowIndex(shuffled).takeIf { it != C.INDEX_UNSET }) {
        timeline.getNextWindowIndex(it, Player.REPEAT_MODE_OFF, shuffled).takeIf { next -> next != C.INDEX_UNSET }
    }
        .filter { it < mediaItemCount }
        .map { QueueEntry(it, getMediaItemAt(it).toTrack()) }
        .toList()
}

fun Player.snapshot(): PlayerState {
    val track = currentMediaItem?.toTrack()
    return PlayerState(
        track = track,
        currentIndex = currentMediaItemIndex,
        playing = playWhenReady && playbackState != Player.STATE_IDLE && playbackState != Player.STATE_ENDED,
        buffering = playWhenReady && playbackState == Player.STATE_BUFFERING,
        positionMs = currentPosition,
        durationMs = duration.takeIf { it != C.TIME_UNSET && it > 0 } ?: ((track?.durationSec ?: 0) * 1000L),
        shuffle = shuffleModeEnabled,
        repeat = when (repeatMode) {
            Player.REPEAT_MODE_ALL -> Repeat.ALL
            Player.REPEAT_MODE_ONE -> Repeat.ONE
            else -> Repeat.OFF
        },
        queue = queueInPlayOrder(),
        error = playerError?.let(::playbackMessage),
    )
}
