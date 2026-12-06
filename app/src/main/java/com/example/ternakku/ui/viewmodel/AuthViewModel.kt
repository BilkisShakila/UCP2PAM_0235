package com.example.ternakku.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.network.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isAuthSuccess: Boolean = false
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)
    private val apiService = RetrofitClient.getApiService(application)
    private val repository = AuthRepository(apiService, tokenManager)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val tokenFlow = tokenManager.tokenFlow

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Email dan password wajib diisi")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = repository.login(email.trim(), password)
            result.onSuccess { msg ->
                _uiState.value = AuthUiState(successMessage = msg, isAuthSuccess = true)
            }.onFailure { err ->
                _uiState.value = AuthUiState(errorMessage = err.message)
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Semua kolom wajib diisi")
            return
        }
        if (password.length < 8) {
            _uiState.value = AuthUiState(errorMessage = "Password minimal 8 karakter")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = repository.register(username.trim(), email.trim(), password)
            result.onSuccess { msg ->
                _uiState.value = AuthUiState(successMessage = msg, isAuthSuccess = true)
            }.onFailure { err ->
                _uiState.value = AuthUiState(errorMessage = err.message)
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            resetState()
            onLoggedOut()
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState()
    }
}