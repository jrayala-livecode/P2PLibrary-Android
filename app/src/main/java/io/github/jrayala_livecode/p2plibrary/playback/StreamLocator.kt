package io.github.jrayala_livecode.p2plibrary.playback

import android.net.Uri
import androidx.core.net.toUri
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.ResolvingDataSource
import io.github.jrayala_livecode.p2plibrary.server.ServerUrl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.runBlocking
import java.io.IOException
import java.io.InterruptedIOException
import java.util.concurrent.ConcurrentHashMap

/** Progress of the songs being fetched, by recording id. */
class ResolveBoard {
    private val mutable = MutableStateFlow<Map<String, Resolving>>(emptyMap())
    val states: StateFlow<Map<String, Resolving>> = mutable.asStateFlow()

    fun set(mbid: String, state: Resolving) = mutable.update { it + (mbid to state) }
    fun clear(mbid: String) = mutable.update { it - mbid }
}

/** The configured server, as the player sees it. */
data class StreamServer(val url: ServerUrl, val resolver: TrackResolver)

class StreamFailed(message: String, val code: String?) : IOException(message)

/**
 * Runs on the player's loading thread and blocks it while a missing song downloads, so the
 * player simply stays "buffering" and starts by itself. Skipping the song interrupts it.
 */
class StreamLocator(
    private val server: () -> StreamServer?,
    private val board: ResolveBoard,
) : ResolvingDataSource.Resolver {
    private val found = ConcurrentHashMap<String, Uri>()

    override fun resolveDataSpec(dataSpec: DataSpec): DataSpec {
        val ref = TrackRef.from(dataSpec.uri) ?: return dataSpec
        val current = server() ?: throw StreamFailed("No server is set up.", null)
        val key = current.url.base + ref.recordingMbid
        val uri = found[key] ?: locate(current, ref).also { found[key] = it }
        return dataSpec.withUri(uri)
    }

    private fun locate(current: StreamServer, ref: TrackRef): Uri {
        val path = if (ref.owned) {
            "/api/media/${Uri.encode(ref.recordingMbid)}"
        } else {
            try {
                runBlocking {
                    current.resolver.resolve(ref.recordingMbid, ref.releaseMbid) {
                        board.set(ref.recordingMbid, it)
                    }
                }
            } catch (e: ResolveFailed) {
                throw StreamFailed(e.message.orEmpty(), e.code)
            } catch (_: InterruptedException) {
                throw InterruptedIOException()
            } finally {
                board.clear(ref.recordingMbid)
            }
        }
        return current.url.resolve(path)!!.toUri()
    }

    fun forget() = found.clear()
}
