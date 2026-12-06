package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.network.ApiService
import org.json.JSONObject

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun register(username: String, email: String, password: String): Result<String> {
        return try {
            val response = apiService.register(RegisterRequest(username, email, password))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string(), "Registrasi gagal")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun login(email: String, password: String): Result<String> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (!body.token.isNullOrEmpty()) {
                    tokenManager.saveToken(body.token)
                    Result.success(body.message)
                } else {
                    Result.failure(Exception("Token tidak ditemukan pada respons server"))
                }
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string(), "Email atau password salah")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun logout() {
        tokenManager.clearToken()
    }

    private fun parseErrorMessage(errorJson: String?, defaultMsg: String): String {
        if (errorJson.isNullOrEmpty()) return defaultMsg
        return try {
            JSONObject(errorJson).optString("message", defaultMsg)
        } catch (e: Exception) {
            defaultMsg
        }
    }
}