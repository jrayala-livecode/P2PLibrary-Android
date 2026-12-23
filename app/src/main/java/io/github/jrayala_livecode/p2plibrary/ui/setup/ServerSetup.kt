package io.github.jrayala_livecode.p2plibrary.ui.setup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.jrayala_livecode.p2plibrary.di.AppGraph
import io.github.jrayala_livecode.p2plibrary.server.ServerUrl

/** Wires the setup screen to the app; used on first start and from settings. */
@Composable
fun ServerSetup(graph: AppGraph, current: ServerUrl?, onDone: () -> Unit) {
    val model = viewModel(key = "setup-${current?.base}") {
        SetupViewModel(graph.serverStore, graph::health, current)
    }
    val state by model.state.collectAsStateWithLifecycle()
    SetupScreen(state, model::edit, model::testConnection, onSave = { model.save(onDone) })
}
