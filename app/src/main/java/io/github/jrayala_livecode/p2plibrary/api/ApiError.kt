package io.github.jrayala_livecode.p2plibrary.api

import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

/** Why a request failed, in words a listener understands. */
sealed class ApiError(val message: String) {
    data object Offline : ApiError("Cannot reach your server. Check the network and the address.")
    data class Busy(val retryAfterSec: Int) :
        ApiError("The music catalog is busy. Trying again shortly.")

    data object NotFound : ApiError("That could not be found on the server.")
    data object BadResponse : ApiError("The address answered, but not like a P2PLibrary server.")
    data object Server : ApiError("The server ran into a problem.")

    companion object {
        fun from(error: Throwable): ApiError = when (error) {
            is HttpException -> when (error.code()) {
                503 -> Busy(error.response()?.headers()?.get("Retry-After")?.toIntOrNull() ?: 5)
                404 -> NotFound
                else -> Server
            }
            is SerializationException -> BadResponse
            is IOException -> Offline
            else -> BadResponse
        }
    }
}
