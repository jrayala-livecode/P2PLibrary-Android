package io.github.jrayala_livecode.p2plibrary.ui

import io.github.jrayala_livecode.p2plibrary.api.TrackItem
import io.github.jrayala_livecode.p2plibrary.playback.PlayerController
import io.github.jrayala_livecode.p2plibrary.ui.common.MenuAction
import io.github.jrayala_livecode.p2plibrary.ui.common.TrackActions
import io.github.jrayala_livecode.p2plibrary.ui.nav.Navigator
import io.github.jrayala_livecode.p2plibrary.ui.selection.Selection

/** Changes that need the server or a dialog; the shell decides how to report them. */
interface LibraryRequests {
    fun addToPlaylist(tracks: List<TrackItem>)
    fun download(tracks: List<TrackItem>)
    fun downloadRelease(releaseMbid: String)
}

class PlayingTrackActions(
    private val player: PlayerController,
    private val nav: Navigator,
    private val selection: Selection,
    private val requests: LibraryRequests,
) : TrackActions {
    override fun open(tracks: List<TrackItem>, index: Int) {
        val chosen = tracks.getOrNull(index) ?: return
        if (!chosen.playable) return nav.search("${chosen.artistName} ${chosen.title}")
        val playable = tracks.filter { it.playable }
        player.play(playable, playable.indexOf(chosen).coerceAtLeast(0))
    }

    override fun play(tracks: List<TrackItem>, shuffle: Boolean) =
        player.play(tracks.filter { it.playable }, 0, shuffle)

    override fun downloadRelease(releaseMbid: String) = requests.downloadRelease(releaseMbid)

    override fun menu(track: TrackItem): List<MenuAction> = buildList {
        if (track.playable) {
            add(MenuAction("Play next") { player.playNext(listOf(track)) })
            add(MenuAction("Add to queue") { player.addToQueue(listOf(track)) })
            add(MenuAction("Add to playlist") { requests.addToPlaylist(listOf(track)) })
            if (!track.owned) add(MenuAction("Download") { requests.download(listOf(track)) })
            add(MenuAction("Select") { selection.toggle(track) })
            add(MenuAction("Song page") { nav.song(track.recordingMbid) })
        }
        track.releaseMbid?.let { release -> add(MenuAction("Go to album") { nav.album(release, "release") }) }
        add(MenuAction("Go to artist") { nav.artist(track.artistMbid, track.artistName) })
    }
}
