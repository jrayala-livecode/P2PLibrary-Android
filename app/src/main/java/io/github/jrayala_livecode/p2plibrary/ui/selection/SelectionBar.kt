package io.github.jrayala_livecode.p2plibrary.ui.selection

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.jrayala_livecode.p2plibrary.R
import io.github.jrayala_livecode.p2plibrary.api.TrackItem
import io.github.jrayala_livecode.p2plibrary.ui.common.ActionIcon

data class BulkAction(val label: String, val run: (List<TrackItem>) -> Unit)

@Composable
fun SelectionBar(selection: Selection, actions: List<BulkAction>) {
    if (!selection.active) return
    Surface(color = MaterialTheme.colorScheme.primaryContainer) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ActionIcon(R.drawable.ic_close, "Clear selection", selection::clear)
            Text("${selection.tracks.size} selected")
            actions.forEach { action ->
                TextButton({
                    val tracks = selection.tracks
                    selection.clear()
                    action.run(tracks)
                }) { Text(action.label) }
            }
        }
    }
}
