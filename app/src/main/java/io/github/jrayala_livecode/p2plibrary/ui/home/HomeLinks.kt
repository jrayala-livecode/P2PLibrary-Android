package io.github.jrayala_livecode.p2plibrary.ui.home

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.jrayala_livecode.p2plibrary.api.Home
import io.github.jrayala_livecode.p2plibrary.ui.common.Card
import io.github.jrayala_livecode.p2plibrary.ui.common.SectionTitle
import io.github.jrayala_livecode.p2plibrary.ui.common.Shelf
import io.github.jrayala_livecode.p2plibrary.ui.nav.Navigator

/** Shortcuts to playlists and running downloads. */
fun LazyListScope.homeLinks(home: Home, nav: Navigator) {
    item {
        val running = home.downloads.size
        OutlinedButton(nav::downloads, Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(if (running == 0) "Downloads" else "Downloads · $running in progress")
        }
    }
    if (home.playlists.isNotEmpty()) {
        item { SectionTitle("Playlists") }
        item { Shelf(home.playlists) { Card(it.name, null, it.coverUrl) { nav.playlist(it.id) } } }
    }
}
