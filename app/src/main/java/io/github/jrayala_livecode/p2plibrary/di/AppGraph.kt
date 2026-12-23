package io.github.jrayala_livecode.p2plibrary.di

import android.content.Context
import io.github.jrayala_livecode.p2plibrary.api.ApiFactory
import io.github.jrayala_livecode.p2plibrary.api.SystemApi
import io.github.jrayala_livecode.p2plibrary.api.defaultHttpClient
import io.github.jrayala_livecode.p2plibrary.server.DataStoreServerStore
import io.github.jrayala_livecode.p2plibrary.server.ServerStore
import io.github.jrayala_livecode.p2plibrary.server.ServerUrl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** The single composition root. */
class AppGraph(context: Context) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val http = defaultHttpClient()
    private val apis = ApiFactory(http)
    val serverStore: ServerStore = DataStoreServerStore(context.applicationContext)

    /** Null until loaded; [SessionState.session] is null when no server is configured. */
    val sessions = serverStore.server
        .map { SessionState(it?.let(::session)) }
        .stateIn(scope, SharingStarted.Eagerly, null)

    val activeSession = sessions.filterNotNull().map { it.session }

    suspend fun health(server: ServerUrl) =
        apis.retrofit(server).create(SystemApi::class.java).health()

    private fun session(server: ServerUrl): Session {
        val retrofit = apis.retrofit(server)
        return Session(
            server = server,
            library = retrofit.create(io.github.jrayala_livecode.p2plibrary.api.LibraryApi::class.java),
            catalog = retrofit.create(io.github.jrayala_livecode.p2plibrary.api.CatalogApi::class.java),
        )
    }
}

data class SessionState(val session: Session?)
