package io.github.jrayala_livecode.p2plibrary.ui.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.jrayala_livecode.p2plibrary.api.ApiError
import io.github.jrayala_livecode.p2plibrary.api.Health
import io.github.jrayala_livecode.p2plibrary.server.ServerStore
import io.github.jrayala_livecode.p2plibrary.server.ServerUrl
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SetupState(
    val address: String = "",
    val testing: Boolean = false,
    val message: String? = null,
    val success: Boolean = false,
    val publicWarning: Boolean = false,
)

class SetupViewModel(
    private val store: ServerStore,
    private val health: suspend (ServerUrl) -> Health,
    initial: ServerUrl?,
) : ViewModel() {
    private val mutable = MutableStateFlow(SetupState(address = initial?.base.orEmpty()))
    val state = mutable.asStateFlow()
    private var test: Job? = null

    fun edit(address: String) {
        test?.cancel()
        mutable.value = SetupState(
            address = address,
            publicWarning = ServerUrl.parse(address)?.isPublicCleartext == true,
        )
    }

    fun testConnection() = withUrl { url ->
        val result = health(url)
        val problems = result.checks.filterNot { it.ok }.joinToString { it.name.replace('_', ' ') }
        val message = if (problems.isEmpty()) "Connected." else "Connected. Server reports: $problems."
        mutable.update { it.copy(message = message, success = true) }
    }

    /** Saves only an address that answers as a P2PLibrary server. */
    fun save(onSaved: () -> Unit) = withUrl { url ->
        health(url)
        store.save(url)
        onSaved()
    }

    private fun withUrl(block: suspend (ServerUrl) -> Unit) {
        val url = ServerUrl.parse(mutable.value.address)
        if (url == null) {
            mutable.update { it.copy(message = "Enter an address such as 192.168.1.10:8787.", success = false) }
            return
        }
        test?.cancel()
        test = viewModelScope.launch {
            mutable.update { it.copy(testing = true, message = null, success = false) }
            try {
                block(url)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mutable.update { it.copy(message = ApiError.from(e).message, success = false) }
            }
            mutable.update { it.copy(testing = false) }
        }
    }
}
