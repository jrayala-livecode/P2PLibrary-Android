package io.github.jrayala_livecode.p2plibrary.ui.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.jrayala_livecode.p2plibrary.api.ArtistItem
import io.github.jrayala_livecode.p2plibrary.api.LetterOffset
import io.github.jrayala_livecode.p2plibrary.api.LibraryApi
import io.github.jrayala_livecode.p2plibrary.ui.common.ArtistRow
import io.github.jrayala_livecode.p2plibrary.ui.common.PagedColumn
import io.github.jrayala_livecode.p2plibrary.ui.common.PagedViewModel
import io.github.jrayala_livecode.p2plibrary.ui.nav.Navigator
import kotlinx.coroutines.launch

/** The artist list with an A–Z jump bar (the server's offsets only fit the unfiltered list). */
@Composable
fun ArtistList(
    api: LibraryApi,
    model: PagedViewModel<ArtistItem>,
    q: String?,
    empty: String,
    nav: Navigator,
) {
    val list = remember(q) { model.list(q.orEmpty()) }
    val state = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val letters by produceState(emptyList<LetterOffset>(), q) {
        value = if (q != null) emptyList() else runCatching { api.artistLetters() }.getOrDefault(emptyList())
    }
    Column(Modifier.fillMaxSize()) {
        if (letters.isNotEmpty()) {
            LazyRow {
                items(letters, key = { it.letter }) { letter ->
                    Row(
                        Modifier
                            .clickable(onClickLabel = "Jump to ${letter.letter}") {
                                scope.launch { state.scrollToItem(letter.offset) }
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Text(letter.letter, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        PagedColumn(list, empty, state = state) { _, artist -> ArtistRow(artist) { nav.artist(artist) } }
    }
}
