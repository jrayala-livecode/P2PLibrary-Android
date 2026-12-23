package io.github.jrayala_livecode.p2plibrary.playback

import io.github.jrayala_livecode.p2plibrary.api.ApiError
import io.github.jrayala_livecode.p2plibrary.api.PlayApi
import io.github.jrayala_livecode.p2plibrary.api.PlayRequest
import io.github.jrayala_livecode.p2plibrary.api.PlayResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

/** Where a missing song is on its way to being playable. */
data class Resolving(
    /** starting | busy | queued | searching | downloading | validating */
    val status: String,
    val jobId: String? = null,
    val progress: Double? = null,
    val error: String? = null,
)

class ResolveFailed(message: String, val code: String? = null) : Exception(message)

private const val POLL_MS = 2_000L
private const val MAX_FAILED_POLLS = 15
private const val MAX_BUSY = 10

/**
 * Asks the server for a song and follows the download job until there is something to play.
 * Cancelling the coroutine stops following; the server keeps downloading.
 */
class TrackResolver(private val api: PlayApi) {
    suspend fun resolve(
        recordingMbid: String,
        releaseMbid: String?,
        onState: (Resolving) -> Unit,
    ): String {
        onState(Resolving("starting"))
        var result = start(PlayRequest(recordingMbid, releaseMbid), onState)
        var failures = 0
        while (true) {
            when {
                result.status == "ready" && result.streamUrl != null -> return result.streamUrl!!
                result.status == "failed" -> throw ResolveFailed(failureText(result.error), result.error)
            }
            val jobId = result.jobId ?: throw ResolveFailed(failureText(result.error))
            onState(describe(jobId, result.status))
            delay(POLL_MS)
            try {
                result = api.job(jobId)
                failures = 0
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (++failures >= MAX_FAILED_POLLS) throw ResolveFailed(ApiError.from(e).message)
            }
        }
    }

    private suspend fun start(request: PlayRequest, onState: (Resolving) -> Unit): PlayResult {
        var busy = 0
        while (true) {
            try {
                return api.play(request)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val error = ApiError.from(e)
                if (error !is ApiError.Busy || ++busy > MAX_BUSY) throw ResolveFailed(error.message)
                onState(Resolving("busy"))
                delay(error.retryAfterSec.coerceIn(1, 60) * 1000L)
            }
        }
    }

    /** The job endpoint has no progress, so that comes from the downloads list. */
    private suspend fun describe(jobId: String, status: String): Resolving {
        val item = try {
            api.downloads().firstOrNull { it.jobId == jobId }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        return Resolving(status, jobId, item?.progress, item?.error)
    }
}
