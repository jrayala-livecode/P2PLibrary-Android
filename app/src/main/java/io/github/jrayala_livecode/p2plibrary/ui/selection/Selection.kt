package io.github.jrayala_livecode.p2plibrary.ui.selection

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import io.github.jrayala_livecode.p2plibrary.api.TrackItem

/** Songs picked for a bulk action, in the order they were picked. */
class Selection {
    private var picked by mutableStateOf<Map<String, TrackItem>>(emptyMap())

    val tracks: List<TrackItem> get() = picked.values.toList()
    val active: Boolean get() = picked.isNotEmpty()

    operator fun contains(track: TrackItem) = track.recordingMbid in picked

    fun toggle(track: TrackItem) {
        val id = track.recordingMbid
        picked = if (id in picked) picked - id else picked + (id to track)
    }

    fun clear() {
        picked = emptyMap()
    }
}

val LocalSelection = staticCompositionLocalOf { Selection() }
