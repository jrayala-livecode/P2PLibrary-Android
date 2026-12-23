package io.github.jrayala_livecode.p2plibrary.playback

import io.github.jrayala_livecode.p2plibrary.api.ListenApi
import io.github.jrayala_livecode.p2plibrary.api.Played
import io.github.jrayala_livecode.p2plibrary.api.ScrobbleProgress
import io.github.jrayala_livecode.p2plibrary.api.TrackItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private const val REPORT_EVERY_MS = 5_000L

/**
 * Tells the server what is being listened to. The position sent is capped at the time
 * actually heard, so skipping ahead does not count as listening.
 */
class ListenReporter(
    private val api: () -> ListenApi?,
    private val scope: CoroutineScope,
) {
    private var heardMs = 0L
    private var sinceReportMs = REPORT_EVERY_MS
    private var logged = false

    /** A song started over or a different one began. */
    fun reset() {
        heardMs = 0
        sinceReportMs = REPORT_EVERY_MS
        logged = false
    }

    /** Call while audio is actually coming out. */
    fun heard(track: TrackItem, positionMs: Long, durationMs: Long, elapsedMs: Long) {
        val server = api() ?: return
        heardMs += elapsedMs
        sinceReportMs += elapsedMs
        if (!logged) {
            logged = true
            send { server.played(Played(track.recordingMbid)) }
        }
        if (sinceReportMs < REPORT_EVERY_MS) return
        sinceReportMs = 0
        val report = ScrobbleProgress(
            recordingMbid = track.recordingMbid,
            artist = track.artistName,
            track = track.title,
            album = track.albumTitle,
            durationSec = track.durationSec ?: (durationMs / 1000).toInt().takeIf { it > 0 },
            positionSec = minOf(positionMs, heardMs) / 1000.0,
        )
        send { server.progress(report) }
    }

    /** Best effort: a lost report must never disturb playback. */
    private fun send(request: suspend () -> Unit) {
        scope.launch {
            try {
                request()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }
}
