package io.github.jrayala_livecode.p2plibrary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.jrayala_livecode.p2plibrary.ui.setup.SetupScreen
import io.github.jrayala_livecode.p2plibrary.ui.setup.SetupViewModel
import io.github.jrayala_livecode.p2plibrary.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val graph = (application as P2pApp).graph
        setContent {
            AppTheme {
                val model = viewModel { SetupViewModel(graph.serverStore, graph::health, null) }
                val state by model.state.collectAsStateWithLifecycle()
                SetupScreen(state, model::edit, model::testConnection, onSave = { model.save {} })
            }
        }
    }
}
