package com.example.ternakku.data.remote

import com.example.ternakku.data.model.ApiErrorResponse
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException

object ErrorParser {

    private val gson = Gson()

    fun parseHttpError(response: Response<*>): String {
        val rawBody = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }

        if (!rawBody.isNullOrBlank()) {
            try {
                val parsed = gson.fromJson(rawBody, ApiErrorResponse::class.java)
                val firstValidationMsg = parsed?.errors?.firstOrNull()?.msg
                if (!firstValidationMsg.isNullOrBlank()) {
                    return firstValidationMsg
                }
                if (!parsed?.message.isNullOrBlank()) {
                    return parsed.message
                }
            } catch (_: Exception) {
                // Fall back to HTTP status message when error body is non-JSON.
            }
        }

        return when (response.code()) {
            401 -> "Sesi tidak valid atau belum login."
            403 -> "Token tidak valid atau sudah kedaluwarsa. Silakan login ulang."
            404 -> "Data tidak ditemukan."
            else -> "Permintaan gagal (HTTP ${response.code()})."
        }
    }

    fun parseException(throwable: Throwable): String = when (throwable) {
        is IOException -> "Tidak dapat terhubung ke server. Pastikan server backend aktif."
        else -> throwable.localizedMessage ?: "Terjadi kesalahan yang tidak diketahui."
    }
}
