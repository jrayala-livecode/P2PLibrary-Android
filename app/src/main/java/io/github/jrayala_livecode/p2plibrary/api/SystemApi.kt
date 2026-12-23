package io.github.jrayala_livecode.p2plibrary.api

import kotlinx.serialization.Serializable
import retrofit2.http.GET

@Serializable
data class HealthCheck(val name: String, val ok: Boolean, val detail: String? = null)

@Serializable
data class Health(val ok: Boolean, val checks: List<HealthCheck> = emptyList())

interface SystemApi {
    @GET("api/health")
    suspend fun health(): Health
}
