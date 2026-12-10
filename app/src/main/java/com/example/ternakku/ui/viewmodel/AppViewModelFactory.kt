package com.example.ternakku.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val tokenManager: TokenManager = TokenManager(appContext)
    private val apiService = RetrofitClient.createApiService(tokenManager)
    val authRepository: AuthRepository = AuthRepository(apiService, tokenManager)
    val hewanRepository: HewanRepository = HewanRepository(apiService, tokenManager)
}

class AppViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(container.authRepository) as T
            }
            modelClass.isAssignableFrom(KatalogViewModel::class.java) -> {
                KatalogViewModel(container.hewanRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    companion object {
        @Volatile
        private var containerInstance: AppContainer? = null

        fun getInstance(context: Context): AppViewModelFactory {
            val container = containerInstance ?: synchronized(this) {
                containerInstance ?: AppContainer(context).also { containerInstance = it }
            }
            return AppViewModelFactory(container)
        }
    }
}
