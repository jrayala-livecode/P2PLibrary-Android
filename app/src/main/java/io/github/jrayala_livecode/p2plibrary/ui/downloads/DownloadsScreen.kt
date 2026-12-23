package io.github.jrayala_livecode.p2plibrary.ui.downloads

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import io.github.jrayala_livecode.p2plibrary.api.ApiError
import io.github.jrayala_livecode.p2plibrary.api.DownloadApi
import io.github.jrayala_livecode.p2plibrary.api.DownloadItem
import io.github.jrayala_livecode.p2plibrary.api.Monitor
import io.github.jrayala_livecode.p2plibrary.api.PlayRequest
import io.github.jrayala_livecode.p2plibrary.playback.JobCanceller
import io.github.jrayala_livecode.p2plibrary.playback.failureText
import io.github.jrayala_livecode.p2plibrary.playback.statusText
import io.github.jrayala_livecode.p2plibrary.ui.common.Cover
import io.github.jrayala_livecode.p2plibrary.ui.common.LoadingView
import io.github.jrayala_livecode.p2plibrary.ui.common.MediaRow
import io.github.jrayala_livecode.p2plibrary.ui.common.MessageView
import io.github.jrayala_livecode.p2plibrary.ui.common.ScreenHeader
import io.github.jrayala_livecode.p2plibrary.ui.common.SectionTitle
import io.github.jrayala_livecode.p2plibrary.ui.nav.Navigator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val REFRESH_MS = 3_000L

/** Live view of the server's downloads; refreshes only while it is on screen. */
@Composable
fun DownloadsScreen(api: DownloadApi, canceller: JobCanceller, nav: Navigator) {
    var monitor by remember { mutableStateOf<Monitor?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var canStop by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(api, owner) {
        owner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                try {
                    monitor = api.monitor()
                    error = null
                    if (monitor?.active?.isNotEmpty() == true) canStop = canceller.isSupported()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    error = ApiError.from(e).message
                }
                delay(REFRESH_MS)
            }
        }
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Downloads", nav::back)
        val data = monitor
        if (data == null) {
            error?.let { MessageView(it) } ?: LoadingView()
            return@Column
        }
        error?.let { Text(it, Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error) }
        DownloadList(
            data,
            canStop,
            onStop = { scope.launch { canceller.cancel(it.jobId) } },
            onRetry = {
                scope.launch {
                    try {
                        api.download(PlayRequest(it.recordingMbid, it.releaseMbid))
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        error = ApiError.from(e).message
                    }
                }
            },
        )
    }
}

@Composable
fun DownloadList(data: Monitor, canStop: Boolean, onStop: (DownloadItem) -> Unit, onRetry: (DownloadItem) -> Unit) {
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Text(if (data.soulseekOk) "Soulseek is running." else "The Soulseek app is not answering.")
                data.disk?.let { Text("${it.freeBytes / 1_000_000_000} GB free on the server.") }
            }
        }
        if (data.active.isEmpty() && data.failed.isEmpty() && data.finished.isEmpty()) {
            item { Text("No downloads in the last day.", Modifier.padding(16.dp)) }
        }
        section("In progress", data.active, { statusText(it.status, it.progress, it.error) }) { item ->
            if (canStop) TextButton({ onStop(item) }) { Text("Stop") }
        }
        section("Could not download", data.failed, { failureText(it.error) }) { item ->
            TextButton({ onRetry(item) }) { Text("Try again") }
        }
        section("Finished", data.finished, { "In your library" }) {}
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.section(
    title: String,
    rows: List<DownloadItem>,
    status: (DownloadItem) -> String,
    trailing: @Composable (DownloadItem) -> Unit,
) {
    if (rows.isEmpty()) return
    item { SectionTitle(title) }
    items(rows, key = { it.jobId }) { row ->
        MediaRow(
            title = row.title,
            subtitle = "${row.artistName} · ${status(row)}",
            leading = { Cover(row.coverUrl, 48.dp) },
            trailing = { trailing(row) },
        )
    }
}
