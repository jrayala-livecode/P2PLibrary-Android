package io.github.jrayala_livecode.p2plibrary.di

import android.content.Context
import io.github.jrayala_livecode.p2plibrary.api.ApiFactory
import io.github.jrayala_livecode.p2plibrary.api.SystemApi
import io.github.jrayala_livecode.p2plibrary.api.defaultHttpClient
import io.github.jrayala_livecode.p2plibrary.server.DataStoreServerStore
import io.github.jrayala_livecode.p2plibrary.server.ServerStore
import io.github.jrayala_livecode.p2plibrary.server.ServerUrl

/** The single composition root. */
class AppGraph(context: Context) {
    val http = defaultHttpClient()
    private val apis = ApiFactory(http)
    val serverStore: ServerStore = DataStoreServerStore(context.applicationContext)

    suspend fun health(server: ServerUrl) =
        apis.retrofit(server).create(SystemApi::class.java).health()
}
