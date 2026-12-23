package io.github.jrayala_livecode.p2plibrary.ui.explore

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.jrayala_livecode.p2plibrary.api.DiscoveryApi
import io.github.jrayala_livecode.p2plibrary.api.Explore
import io.github.jrayala_livecode.p2plibrary.ui.common.ArtistRow
import io.github.jrayala_livecode.p2plibrary.ui.common.LoadState
import io.github.jrayala_livecode.p2plibrary.ui.common.LoadViewModel
import io.github.jrayala_livecode.p2plibrary.ui.common.Loaded
import io.github.jrayala_livecode.p2plibrary.ui.common.MessageView
import io.github.jrayala_livecode.p2plibrary.ui.common.ScreenHeader
import io.github.jrayala_livecode.p2plibrary.ui.common.SectionTitle
import io.github.jrayala_livecode.p2plibrary.ui.nav.Navigator

@Composable
fun ExploreScreen(api: DiscoveryApi, nav: Navigator) {
    val model = viewModel { LoadViewModel { api.explore() } }
    val state by model.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Explore")
        if (state is LoadState.Loading) {
            Text("Finding artists for you. This can take a minute.", Modifier.padding(horizontal = 16.dp))
        }
        Loaded(model) { ExploreBody(it, nav) }
    }
}

@Composable
private fun ExploreBody(explore: Explore, nav: Navigator) {
    if (explore.youMightLike.isEmpty()) {
        MessageView("No suggestions yet. Add some music to your library first.")
        return
    }
    LazyColumn(Modifier.fillMaxSize()) {
        item { SectionTitle("You might like") }
        items(explore.youMightLike) { artist -> ArtistRow(artist) { nav.artist(artist) } }
        explore.somethingDifferent?.let { other ->
            item { SectionTitle("Something different") }
            item { ArtistRow(other) { nav.artist(other) } }
        }
    }
}
