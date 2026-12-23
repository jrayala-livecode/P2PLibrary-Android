package io.github.jrayala_livecode.p2plibrary.playback

import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService.LibraryParams
import androidx.media3.session.MediaLibraryService.MediaLibrarySession
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSession.ControllerInfo
import androidx.media3.session.MediaSession.MediaItemsWithStartPosition
import androidx.media3.session.SessionError
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import io.github.jrayala_livecode.p2plibrary.api.ApiError
import io.github.jrayala_livecode.p2plibrary.browse.LibraryBrowser
import io.github.jrayala_livecode.p2plibrary.browse.NoServer
import io.github.jrayala_livecode.p2plibrary.browse.Picked
import io.github.jrayala_livecode.p2plibrary.browse.SongId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private fun <T> CoroutineScope.future(block: suspend () -> T): ListenableFuture<T> {
    val result = SettableFuture.create<T>()
    launch {
        try {
            result.set(block())
        } catch (e: CancellationException) {
            result.cancel(false)
            throw e
        } catch (e: Exception) {
            result.setException(e)
        }
    }
    return result
}

private fun <T : Any> failure(error: Exception): LibraryResult<T> {
    val message = if (error is NoServer) error.message.orEmpty() else ApiError.from(error).message
    return LibraryResult.ofError(SessionError(SessionError.ERROR_IO, message))
}

/** Translates media browser requests to the [LibraryBrowser]. */
class LibraryCallback(
    private val browser: LibraryBrowser,
    private val scope: CoroutineScope,
) : MediaLibrarySession.Callback {
    private fun <T : Any> answer(block: suspend () -> LibraryResult<T>) = scope.future {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            failure(e)
        }
    }

    override fun onGetLibraryRoot(
        session: MediaLibrarySession,
        browser: ControllerInfo,
        params: LibraryParams?,
    ): ListenableFuture<LibraryResult<MediaItem>> =
        Futures.immediateFuture(LibraryResult.ofItem(this.browser.root, params))

    override fun onGetChildren(
        session: MediaLibrarySession,
        browser: ControllerInfo,
        parentId: String,
        page: Int,
        pageSize: Int,
        params: LibraryParams?,
    ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> = answer {
        LibraryResult.ofItemList(this.browser.children(parentId, page, pageSize), params)
    }

    override fun onGetItem(
        session: MediaLibrarySession,
        browser: ControllerInfo,
        mediaId: String,
    ): ListenableFuture<LibraryResult<MediaItem>> = answer {
        this.browser.item(mediaId)?.let { LibraryResult.ofItem(it, null) }
            ?: LibraryResult.ofError(SessionError.ERROR_BAD_VALUE)
    }

    override fun onSearch(
        session: MediaLibrarySession,
        browser: ControllerInfo,
        query: String,
        params: LibraryParams?,
    ): ListenableFuture<LibraryResult<Void>> = answer {
        val count = this.browser.search(query).size
        session.notifySearchResultChanged(browser, query, count, params)
        LibraryResult.ofVoid()
    }

    override fun onGetSearchResult(
        session: MediaLibrarySession,
        browser: ControllerInfo,
        query: String,
        page: Int,
        pageSize: Int,
        params: LibraryParams?,
    ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> = answer {
        val found = this.browser.search(query)
        val from = (page.toLong() * pageSize).coerceAtMost(found.size.toLong()).toInt()
        LibraryResult.ofItemList(found.drop(from).take(pageSize), params)
    }

    override fun onAddMediaItems(
        mediaSession: MediaSession,
        controller: ControllerInfo,
        mediaItems: List<MediaItem>,
    ): ListenableFuture<List<MediaItem>> = scope.future { mediaItems.flatMap { playable(it) } }

    /** A single pick from a browser brings the rest of its list with it. */
    override fun onSetMediaItems(
        mediaSession: MediaSession,
        controller: ControllerInfo,
        mediaItems: List<MediaItem>,
        startIndex: Int,
        startPositionMs: Long,
    ): ListenableFuture<MediaItemsWithStartPosition> {
        val single = mediaItems.singleOrNull()
        val song = single?.let { SongId.from(it.mediaId) }
        val query = single?.requestMetadata?.searchQuery
        if (song == null && query == null) {
            return super.onSetMediaItems(mediaSession, controller, mediaItems, startIndex, startPositionMs)
        }
        return scope.future {
            val picked: Picked = if (song != null) browser.pick(song) else browser.play(query.orEmpty())
            MediaItemsWithStartPosition(picked.items, picked.start, C.TIME_UNSET)
        }
    }

    private suspend fun playable(item: MediaItem): List<MediaItem> {
        val song = SongId.from(item.mediaId)
        val query = item.requestMetadata.searchQuery
        return when {
            song != null -> browser.pick(song).let { listOf(it.items[it.start]) }
            query != null -> browser.play(query).items
            else -> listOf(item.withTrackUri())
        }
    }
}
