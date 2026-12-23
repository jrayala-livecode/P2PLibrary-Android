package io.github.jrayala_livecode.p2plibrary.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.jrayala_livecode.p2plibrary.api.ApiError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface LoadState<out T> {
    data object Loading : LoadState<Nothing>
    data class Ready<T>(val value: T) : LoadState<T>
    data class Failed(val error: ApiError) : LoadState<Nothing>
}

private const val BUSY_RETRIES = 3

/** Runs a request, waiting out "server busy" answers as long as Retry-After says. */
suspend fun <T> retryWhenBusy(onBusy: (ApiError) -> Unit = {}, request: suspend () -> T): T {
    var attempts = 0
    while (true) {
        try {
            return request()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val error = ApiError.from(e)
            if (error !is ApiError.Busy || ++attempts > BUSY_RETRIES) throw e
            onBusy(error)
            delay(error.retryAfterSec.coerceIn(1, 30) * 1000L)
        }
    }
}

/** One screen's worth of data: loading, ready or failed, with retry. */
class LoadViewModel<T>(private val fetch: suspend () -> T) : ViewModel() {
    private val mutable = MutableStateFlow<LoadState<T>>(LoadState.Loading)
    val state = mutable.asStateFlow()
    private var job: Job? = null

    init {
        load()
    }

    /** Keeps showing the old value while refreshing. */
    fun load() {
        job?.cancel()
        if (mutable.value !is LoadState.Ready) mutable.value = LoadState.Loading
        job = viewModelScope.launch {
            try {
                mutable.value = LoadState.Ready(
                    retryWhenBusy({ if (mutable.value !is LoadState.Ready) mutable.value = LoadState.Failed(it) }, fetch),
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mutable.value = LoadState.Failed(ApiError.from(e))
            }
        }
    }
}
