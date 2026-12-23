package io.github.jrayala_livecode.p2plibrary.playback

import io.github.jrayala_livecode.p2plibrary.api.CancelApi
import kotlinx.coroutines.CancellationException

private const val PROBE_ID = "capability-probe"

/** Stopping a search exists only on some servers. */
class JobCanceller(private val api: CancelApi) {
    private var supported: Boolean? = null

    /**
     * Asks to cancel a job that cannot exist: a server with the route answers with JSON,
     * one without it answers with a plain "404 Not Found". Neither changes anything.
     */
    suspend fun isSupported(): Boolean = supported ?: try {
        val response = api.cancel(PROBE_ID)
        val type = response.errorBody()?.contentType() ?: response.body()?.contentType()
        (type?.subtype == "json").also { supported = it }
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        false
    }

    suspend fun cancel(jobId: String): Boolean = try {
        api.cancel(jobId).isSuccessful
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        false
    }
}
