package io.github.jrayala_livecode.p2plibrary.ui

import io.github.jrayala_livecode.p2plibrary.api.TrackItem
import io.github.jrayala_livecode.p2plibrary.playback.PlayerController
import io.github.jrayala_livecode.p2plibrary.ui.common.MenuAction
import io.github.jrayala_livecode.p2plibrary.ui.common.TrackActions
import io.github.jrayala_livecode.p2plibrary.ui.nav.Navigator

class PlayingTrackActions(
    private val player: PlayerController,
    private val nav: Navigator,
) : TrackActions {
    override fun open(tracks: List<TrackItem>, index: Int) {
        val chosen = tracks.getOrNull(index) ?: return
        if (!chosen.playable) return nav.search("${chosen.artistName} ${chosen.title}")
        val playable = tracks.filter { it.playable }
        player.play(playable, playable.indexOf(chosen).coerceAtLeast(0))
    }

    override fun play(tracks: List<TrackItem>, shuffle: Boolean) =
        player.play(tracks.filter { it.playable }, 0, shuffle)

    override fun menu(track: TrackItem): List<MenuAction> = buildList {
        if (track.playable) {
            add(MenuAction("Play next") { player.playNext(listOf(track)) })
            add(MenuAction("Add to queue") { player.addToQueue(listOf(track)) })
            add(MenuAction("Song page") { nav.song(track.recordingMbid) })
        }
        track.releaseMbid?.let { release -> add(MenuAction("Go to album") { nav.album(release, "release") }) }
        add(MenuAction("Go to artist") { nav.artist(track.artistMbid, track.artistName) })
    }
}
