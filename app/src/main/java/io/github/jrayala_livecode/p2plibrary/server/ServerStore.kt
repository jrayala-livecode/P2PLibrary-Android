package io.github.jrayala_livecode.p2plibrary.server

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface ServerStore {
    val server: Flow<ServerUrl?>
    suspend fun save(url: ServerUrl)
}

private val Context.settings by preferencesDataStore("server")
private val URL = stringPreferencesKey("url")

class DataStoreServerStore(private val context: Context) : ServerStore {
    override val server: Flow<ServerUrl?> =
        context.settings.data.map { prefs -> prefs[URL]?.let(ServerUrl::parse) }

    override suspend fun save(url: ServerUrl) {
        context.settings.edit { it[URL] = url.base }
    }
}
