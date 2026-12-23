package io.github.jrayala_livecode.p2plibrary.playback

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.ResolvingDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy

/** A song the server could not fetch must not be asked for again behind the user's back. */
private class NoRetryForFetch : DefaultLoadErrorHandlingPolicy() {
    override fun getRetryDelayMsFor(info: LoadErrorHandlingPolicy.LoadErrorInfo): Long =
        if (info.exception is StreamFailed) C.TIME_UNSET else super.getRetryDelayMsFor(info)
}

fun buildPlayer(context: Context, locator: StreamLocator): ExoPlayer {
    val data = ResolvingDataSource.Factory(DefaultDataSource.Factory(context), locator)
    return ExoPlayer.Builder(context)
        .setMediaSourceFactory(
            DefaultMediaSourceFactory(data).setLoadErrorHandlingPolicy(NoRetryForFetch()),
        )
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build(),
            /* handleAudioFocus = */ true,
        )
        .setHandleAudioBecomingNoisy(true)
        .setWakeMode(C.WAKE_MODE_NETWORK)
        // A download can keep the player buffering for as long as it takes.
        .setStuckBufferingDetectionTimeoutMs(Int.MAX_VALUE)
        .build()
}
