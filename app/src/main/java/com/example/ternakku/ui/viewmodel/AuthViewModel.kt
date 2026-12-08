package com.example.ternakku.ui.viewmodel

import android.app.Application
import android.util.Patterns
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

    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    }

    private fun isValidUsername(username: String): Boolean {
        return Regex("^[a-zA-Z0-9_]{3,20}$").matches(username.trim())
    }

    fun login(email: String, password: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Email dan password wajib diisi")
            return
        }
        if (!isValidEmail(cleanEmail)) {
            _uiState.value = AuthUiState(errorMessage = "Format email tidak valid (contoh: user@mail.com)")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = repository.login(cleanEmail, password)
            result.onSuccess { msg ->
                _uiState.value = AuthUiState(successMessage = msg, isAuthSuccess = true)
            }.onFailure { err ->
                _uiState.value = AuthUiState(errorMessage = err.message)
            }
        }
    }

    fun register(username: String, email: String, password: String, confirmPassword: String) {
        val cleanUsername = username.trim()
        val cleanEmail = email.trim()

        if (cleanUsername.isBlank() || cleanEmail.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
            _uiState.value = AuthUiState(errorMessage = "Semua kolom pendaftaran wajib diisi")
            return
        }
        if (!isValidUsername(cleanUsername)) {
            _uiState.value = AuthUiState(errorMessage = "Username harus 3–20 karakter (huruf, angka, atau underscore tanpa spasi)")
            return
        }
        if (!isValidEmail(cleanEmail)) {
            _uiState.value = AuthUiState(errorMessage = "Format email tidak valid")
            return
        }
        if (password.length < 8) {
            _uiState.value = AuthUiState(errorMessage = "Password minimal 8 karakter")
            return
        }
        if (password != confirmPassword) {
            _uiState.value = AuthUiState(errorMessage = "Konfirmasi password tidak cocok")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = repository.register(cleanUsername, cleanEmail, password)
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