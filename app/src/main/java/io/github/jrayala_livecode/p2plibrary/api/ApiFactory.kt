package io.github.jrayala_livecode.p2plibrary.api

import io.github.jrayala_livecode.p2plibrary.server.ServerUrl
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

val apiJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    coerceInputValues = true
}

/** Explore and first-time catalog pages can take over 30 s while the server asks MusicBrainz. */
fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(10, TimeUnit.SECONDS)
    .readTimeout(120, TimeUnit.SECONDS)
    .build()

class ApiFactory(private val client: OkHttpClient) {
    fun retrofit(server: ServerUrl): Retrofit = Retrofit.Builder()
        .baseUrl(server.base)
        .client(client)
        .addConverterFactory(apiJson.asConverterFactory("application/json".toMediaType()))
        .build()
}
