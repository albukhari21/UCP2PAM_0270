package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import com.example.ternakku.data.remote.ApiService
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    val tokenFlow: Flow<String?> = tokenManager.tokenFlow
    val usernameFlow: Flow<String?> = tokenManager.usernameFlow

    suspend fun login(email: String, password: String): Resource<LoginResponse> {
        return safeApiCall(
            call = { apiService.login(LoginRequest(email.trim(), password)) },
            transform = { response ->
                tokenManager.saveSession(
                    token = response.token,
                    userId = response.user.id,
                    username = response.user.username
                )
                response
            }
        )
    }

    suspend fun register(
        username: String,
        email: String,
        password: String
    ): Resource<RegisterResponse> {
        return safeApiCall(
            call = {
                apiService.register(
                    RegisterRequest(
                        username = username.trim(),
                        email = email.trim(),
                        password = password
                    )
                )
            },
            transform = { it }
        )
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }
}
