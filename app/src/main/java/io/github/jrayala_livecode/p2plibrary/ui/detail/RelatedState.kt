package io.github.jrayala_livecode.p2plibrary.ui.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.jrayala_livecode.p2plibrary.api.Related
import io.github.jrayala_livecode.p2plibrary.ui.common.LoadState
import io.github.jrayala_livecode.p2plibrary.ui.common.LoadViewModel

/** Suggestions are a bonus: they load on their own and never hold up or break a page. */
@Composable
fun rememberRelated(fetch: suspend () -> Related): Related {
    val model = viewModel(key = "related") { LoadViewModel(fetch) }
    val state by model.state.collectAsStateWithLifecycle()
    return (state as? LoadState.Ready)?.value ?: Related()
}
