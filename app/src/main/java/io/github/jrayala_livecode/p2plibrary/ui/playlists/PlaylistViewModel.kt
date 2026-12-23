package io.github.jrayala_livecode.p2plibrary.ui.playlists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.jrayala_livecode.p2plibrary.api.ApiError
import io.github.jrayala_livecode.p2plibrary.api.MoveTrack
import io.github.jrayala_livecode.p2plibrary.api.PlaylistApi
import io.github.jrayala_livecode.p2plibrary.api.PlaylistName
import io.github.jrayala_livecode.p2plibrary.api.PlaylistSummary
import io.github.jrayala_livecode.p2plibrary.api.TrackItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val PAGE = 200

data class PlaylistState(
    val playlist: PlaylistSummary? = null,
    val tracks: List<TrackItem> = emptyList(),
    val error: String? = null,
)

class PlaylistViewModel(private val api: PlaylistApi, private val id: String) : ViewModel() {
    private val mutable = MutableStateFlow(PlaylistState())
    val state = mutable.asStateFlow()

    fun load() = change {}

    fun rename(name: String) = change { api.rename(id, PlaylistName(name)) }

    fun remove(track: TrackItem) = change { api.remove(id, track.recordingMbid) }

    fun move(track: TrackItem, toIndex: Int) = change { api.move(id, MoveTrack(track.recordingMbid, toIndex)) }

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch { guard { api.delete(id); onDeleted() } }
    }

    /** Every edit is followed by a reload, so the screen shows what the server has. */
    private fun change(edit: suspend () -> Unit) {
        viewModelScope.launch {
            guard {
                edit()
                val playlist = api.playlist(id)
                val tracks = mutableListOf<TrackItem>()
                do {
                    val page = api.tracks(id, tracks.size, PAGE)
                    tracks += page.items
                } while (tracks.size < page.total && page.items.isNotEmpty())
                mutable.value = PlaylistState(playlist, tracks)
            }
        }
    }

    private suspend fun guard(block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            mutable.value = mutable.value.copy(error = ApiError.from(e).message)
        }
    }
}
