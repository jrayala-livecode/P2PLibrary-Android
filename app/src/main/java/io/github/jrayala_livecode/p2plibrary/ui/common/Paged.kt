package io.github.jrayala_livecode.p2plibrary.ui.common

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.jrayala_livecode.p2plibrary.api.ApiError
import io.github.jrayala_livecode.p2plibrary.api.Page
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.job
import kotlinx.coroutines.launch

/**
 * A server list loaded page by page wherever the user scrolls. The list has its full length
 * from the first page on, so scroll position and letter jumps stay valid.
 */
class PagedList<T>(
    private val scope: CoroutineScope,
    private val pageSize: Int,
    private val fetch: suspend (offset: Int, limit: Int) -> Page<T>,
) {
    private val pages = mutableStateMapOf<Int, List<T>>()
    private val requested = mutableSetOf<Int>()

    /** Null until the first page has arrived. */
    var total by mutableStateOf<Int?>(null)
        private set
    var error by mutableStateOf<ApiError?>(null)
        private set

    fun peek(index: Int): T? = pages[index / pageSize]?.getOrNull(index % pageSize)

    /** Call while showing row [index]; fetches its page once. */
    fun require(index: Int) {
        val page = index / pageSize
        if (pages.containsKey(page) || !requested.add(page)) return
        scope.launch {
            try {
                val result = retryWhenBusy({ error = it }) { fetch(page * pageSize, pageSize) }
                pages[page] = result.items
                total = result.total
                error = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                requested.remove(page)
                error = ApiError.from(e)
            }
        }
    }

    fun retry() {
        error = null
        requested.clear()
        require(0)
        pages.keys.toList().forEach(requested::add)
    }

    /** Every row that has arrived, in order, starting at the top. */
    fun loaded(): List<T> = generateSequence(0) { it + 1 }
        .map { pages[it] }
        .takeWhile { it != null }
        .flatMap { it.orEmpty() }
        .toList()

    /** Loaded rows around [index] as one run, and where [index] sits inside it. */
    fun run(index: Int): Pair<List<T>, Int> {
        var first = index / pageSize
        while (pages.containsKey(first - 1)) first--
        val items = generateSequence(first) { it + 1 }
            .map { pages[it] }
            .takeWhile { it != null }
            .flatMap { it.orEmpty() }
            .toList()
        return items to index - first * pageSize
    }
}

/** Keeps one [PagedList] per query so that going back keeps the rows. */
class PagedViewModel<T>(
    private val pageSize: Int,
    private val fetch: (query: String) -> suspend (Int, Int) -> Page<T>,
) : ViewModel() {
    private var query: String? = null
    private var current: PagedList<T>? = null
    private var listJob: Job? = null

    fun list(forQuery: String): PagedList<T> {
        current?.takeIf { forQuery == query }?.let { return it }
        listJob?.cancel()
        val job = SupervisorJob(viewModelScope.coroutineContext.job)
        listJob = job
        query = forQuery
        return PagedList(CoroutineScope(viewModelScope.coroutineContext + job), pageSize, fetch(forQuery))
            .also {
                current = it
                it.require(0)
            }
    }
}
