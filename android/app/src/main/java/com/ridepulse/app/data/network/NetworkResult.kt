package com.ridepulse.app.data.network

import com.google.gson.Gson
import com.ridepulse.app.data.model.ApiErrorBody
import retrofit2.Response

class ApiException(message: String) : Exception(message)

/**
 * Wraps a Retrofit call, converting HTTP error bodies (`{"errors": [...]}`)
 * and network exceptions into a user-readable [ApiException] so the UI
 * layer never has to parse raw error JSON or catch raw IOExceptions itself.
 */
suspend fun <T> safeApiCall(block: suspend () -> Response<T>): Result<T> = try {
    val response = block()
    if (response.isSuccessful && response.body() != null) {
        Result.success(response.body()!!)
    } else {
        Result.failure(ApiException(parseError(response)))
    }
} catch (e: Exception) {
    Result.failure(ApiException(e.localizedMessage ?: "Network error. Please check your connection."))
}

private fun parseError(response: Response<*>): String = try {
    val errorBody = response.errorBody()?.string()
    val parsed = Gson().fromJson(errorBody, ApiErrorBody::class.java)
    parsed?.errors?.joinToString("\n")?.takeIf { it.isNotBlank() } ?: "Something went wrong (${response.code()})."
} catch (e: Exception) {
    "Something went wrong (${response.code()})."
}
