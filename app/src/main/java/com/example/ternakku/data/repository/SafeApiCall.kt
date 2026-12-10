package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.ErrorParser
import retrofit2.Response

suspend fun <T, R> safeApiCall(
    tokenManager: TokenManager? = null,
    call: suspend () -> Response<T>,
    transform: suspend (T) -> R
): Resource<R> {
    return try {
        val response = call()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Resource.Success(transform(body))
        } else {
            val isUnauthorized = response.code() == 401 || response.code() == 403
            if (isUnauthorized && tokenManager != null) {
                tokenManager.clearSession()
            }
            Resource.Error(
                message = ErrorParser.parseHttpError(response),
                isUnauthorized = isUnauthorized
            )
        }
    } catch (e: Exception) {
        Resource.Error(ErrorParser.parseException(e))
    }
}
