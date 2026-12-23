package io.github.jrayala_livecode.p2plibrary.actions

import io.github.jrayala_livecode.p2plibrary.api.AddTracks
import io.github.jrayala_livecode.p2plibrary.api.ApiError
import io.github.jrayala_livecode.p2plibrary.api.DownloadApi
import io.github.jrayala_livecode.p2plibrary.api.PlayRequest
import io.github.jrayala_livecode.p2plibrary.api.PlaylistApi
import io.github.jrayala_livecode.p2plibrary.api.PlaylistName
import io.github.jrayala_livecode.p2plibrary.api.PlaylistTrack
import io.github.jrayala_livecode.p2plibrary.api.ReleaseRequest
import io.github.jrayala_livecode.p2plibrary.api.TrackItem
import kotlinx.coroutines.CancellationException

private const val MAX_BULK = 2_000

private fun songs(count: Int) = if (count == 1) "1 song" else "$count songs"

/** Changes the user asks for; each answers with the sentence to show. */
class MusicActions(private val playlists: PlaylistApi, private val downloads: DownloadApi) {

    suspend fun addToPlaylist(id: String, name: String, tracks: List<TrackItem>): String = attempt {
        val body = tracks.filter { it.playable }.take(MAX_BULK).map {
            PlaylistTrack(it.recordingMbid, it.releaseMbid, it.title, it.artistName, it.artistMbid, it.durationSec)
        }
        val result = playlists.add(id, AddTracks(body))
        val skipped = if (result.skipped > 0) " (${result.skipped} already there)" else ""
        "Added ${songs(result.added)} to $name$skipped."
    }

    suspend fun addToNewPlaylist(name: String, tracks: List<TrackItem>): String = attempt {
        val created = playlists.create(PlaylistName(name))
        addToPlaylist(created.id, created.name, tracks)
    }

    /** Only songs that are not in the library yet are requested. */
    suspend fun download(tracks: List<TrackItem>): String = attempt {
        val wanted = tracks.filter { it.playable && !it.owned }
        if (wanted.isEmpty()) return@attempt "Already in your library."
        var queued = 0
        var failed = 0
        // One at a time: the server looks every song up in MusicBrainz, which is rate limited.
        for (track in wanted) {
            val result = downloads.download(PlayRequest(track.recordingMbid, track.releaseMbid))
            if (result.status == "failed") failed++ else queued++
        }
        "Downloading ${songs(queued)}." + if (failed > 0) " ${songs(failed)} could not be queued." else ""
    }

    suspend fun downloadRelease(releaseMbid: String): String = attempt {
        val queued = downloads.downloadRelease(ReleaseRequest(releaseMbid)).queued
        if (queued == 0) "Nothing new to download." else "Downloading ${songs(queued)}."
    }

    private suspend fun attempt(block: suspend () -> String): String = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        ApiError.from(e).message
    }
}
