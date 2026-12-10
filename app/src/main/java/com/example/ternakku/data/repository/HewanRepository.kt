package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService

class HewanRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    suspend fun getAllHewan(query: String? = null): Resource<List<HewanDto>> {
        val cleanQuery = query?.trim()?.takeIf { it.isNotEmpty() }
        return safeApiCall(
            tokenManager = tokenManager,
            call = { apiService.getAllHewan(cleanQuery) },
            transform = { response ->
                if (cleanQuery == null) {
                    response.data
                } else {
                    // Fallback client-side filter if starter backend ignores ?search=.
                    response.data.filter { item ->
                        item.nama.contains(cleanQuery, ignoreCase = true) ||
                            item.jenis.contains(cleanQuery, ignoreCase = true) ||
                            item.status.contains(cleanQuery, ignoreCase = true)
                    }
                }
            }
        )
    }

    suspend fun getHewanById(id: Int): Resource<HewanDto> {
        return safeApiCall(
            tokenManager = tokenManager,
            call = { apiService.getHewanById(id) },
            transform = { it.data }
        )
    }

    suspend fun createHewan(request: HewanRequest): Resource<HewanDto> {
        return safeApiCall(
            tokenManager = tokenManager,
            call = { apiService.createHewan(request) },
            transform = { it.data }
        )
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Resource<HewanDto> {
        return safeApiCall(
            tokenManager = tokenManager,
            call = { apiService.updateHewan(id, request) },
            transform = { it.data }
        )
    }

    suspend fun deleteHewan(id: Int): Resource<String> {
        return safeApiCall(
            tokenManager = tokenManager,
            call = { apiService.deleteHewan(id) },
            transform = { it.message }
        )
    }
}
