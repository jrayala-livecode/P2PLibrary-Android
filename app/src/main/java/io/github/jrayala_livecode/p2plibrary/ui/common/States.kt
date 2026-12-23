package io.github.jrayala_livecode.p2plibrary.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LoadingView(modifier: Modifier = Modifier.fillMaxSize()) {
    Box(modifier.padding(32.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.semantics { contentDescription = "Loading" })
    }
}

@Composable
fun MessageView(
    text: String,
    modifier: Modifier = Modifier.fillMaxSize(),
    action: String? = null,
    onAction: () -> Unit = {},
) {
    Column(
        modifier.padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        action?.let { Button(onClick = onAction) { Text(it) } }
    }
}

@Composable
fun <T> Loaded(model: LoadViewModel<T>, content: @Composable (T) -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()
    when (val current = state) {
        LoadState.Loading -> LoadingView()
        is LoadState.Failed -> MessageView(current.error.message, action = "Try again", onAction = model::load)
        is LoadState.Ready -> content(current.value)
    }
}

/** A lazy list over a [PagedList] with its loading, empty and error states. */
@Composable
fun <T> PagedColumn(
    list: PagedList<T>,
    empty: String,
    modifier: Modifier = Modifier.fillMaxSize(),
    state: LazyListState = rememberLazyListState(),
    row: @Composable (index: Int, item: T) -> Unit,
) {
    val total = list.total
    val error = list.error
    when {
        total == null && error != null ->
            MessageView(error.message, modifier, "Try again", list::retry)
        total == null -> LoadingView(modifier)
        total == 0 -> MessageView(empty, modifier)
        else -> Column(modifier) {
            error?.let { MessageView(it.message, Modifier.fillMaxWidth(), "Try again", list::retry) }
            LazyColumn(Modifier.fillMaxSize(), state) {
                items(total) { index ->
                    LaunchedEffect(list, index) { list.require(index) }
                    val item = list.peek(index)
                    if (item == null) PlaceholderRow() else row(index, item)
                }
            }
        }
    }
}
