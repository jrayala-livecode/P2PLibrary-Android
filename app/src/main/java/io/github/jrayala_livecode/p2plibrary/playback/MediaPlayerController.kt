package io.github.jrayala_livecode.p2plibrary.playback

import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import io.github.jrayala_livecode.p2plibrary.api.TrackItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TICK_MS = 500L

/** Drives [PlaybackService] through a media controller. */
class MediaPlayerController(
    private val context: Context,
    private val scope: CoroutineScope,
    private val imageUrl: (String?) -> String?,
) : PlayerController {
    private val mutable = MutableStateFlow(PlayerState())
    override val state = mutable.asStateFlow()

    private var controller: MediaController? = null
    private val waiting = mutableListOf<(MediaController) -> Unit>()
    private var connecting = false

    /** Connects on first use; [action] runs once connected. */
    private fun connected(action: (MediaController) -> Unit) {
        controller?.let { return action(it) }
        waiting += action
        if (connecting) return
        connecting = true
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            connecting = false
            val built = runCatching { future.get() }.getOrNull() ?: return@addListener waiting.clear()
            controller = built
            built.addListener(object : Player.Listener {
                override fun onEvents(player: Player, events: Player.Events) = publish()
            })
            waiting.forEach { it(built) }
            waiting.clear()
            publish()
            tick()
        }, ContextCompat.getMainExecutor(context))
    }

    fun connect() = connected {}

    /** The service turns the spoken query into songs. */
    fun playSearch(query: String) = connected { player ->
        val request = MediaItem.RequestMetadata.Builder().setSearchQuery(query).build()
        player.setMediaItem(MediaItem.Builder().setRequestMetadata(request).build())
        player.prepare()
        player.play()
    }

    private fun tick() = scope.launch {
        while (true) {
            delay(TICK_MS)
            val player = controller ?: break
            if (player.isPlaying) {
                mutable.value = mutable.value.copy(positionMs = player.currentPosition)
            }
        }
    }

    private fun publish() {
        controller?.let { mutable.value = it.snapshot() }
    }

    override fun play(tracks: List<TrackItem>, start: Int, shuffle: Boolean) = connected { player ->
        if (tracks.isEmpty()) return@connected
        player.shuffleModeEnabled = false
        val first = if (shuffle) tracks.indices.random() else start
        player.setMediaItems(tracks.map { it.toMediaItem(imageUrl) }, first, 0)
        player.shuffleModeEnabled = shuffle
        player.prepare()
        player.play()
    }

    override fun playPause() = connected { player ->
        if (player.isPlaying || (player.playWhenReady && player.playbackState == Player.STATE_BUFFERING)) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_IDLE) player.prepare()
            if (player.playbackState == Player.STATE_ENDED) player.seekTo(0)
            player.play()
        }
    }

    override fun next() = connected { it.seekToNext(); it.prepare() }
    override fun previous() = connected { it.seekToPrevious(); it.prepare() }
    override fun seekTo(positionMs: Long) = connected { it.seekTo(positionMs); publish() }
    override fun toggleShuffle() = connected { it.shuffleModeEnabled = !it.shuffleModeEnabled }

    override fun cycleRepeat() = connected {
        it.repeatMode = when (it.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    override fun playNext(tracks: List<TrackItem>) = connected { player ->
        if (player.mediaItemCount == 0) return@connected play(tracks, 0, false)
        val at = if (player.shuffleModeEnabled) PlayOrder.PLAY_NEXT else player.currentMediaItemIndex + 1
        player.addMediaItems(at, tracks.map { it.toMediaItem(imageUrl) })
    }

    override fun addToQueue(tracks: List<TrackItem>) = connected { player ->
        if (player.mediaItemCount == 0) return@connected play(tracks, 0, false)
        player.addMediaItems(tracks.map { it.toMediaItem(imageUrl) })
    }

    override fun jumpTo(index: Int) = connected {
        it.seekTo(index, 0)
        it.prepare()
        it.play()
    }

    override fun remove(index: Int) = connected { it.removeMediaItem(index) }
    override fun move(from: Int, to: Int) = connected { it.moveMediaItem(from, to) }
}
