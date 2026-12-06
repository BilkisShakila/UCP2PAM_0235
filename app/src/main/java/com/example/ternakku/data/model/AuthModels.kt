package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

// Request untuk Register
data class RegisterRequest(
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

// Response dari Register
data class RegisterResponse(
    @SerializedName("message") val message: String
)

// Request untuk Login
data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

// Response dari Login
data class LoginResponse(
    @SerializedName("message") val message: String,
    @SerializedName("token") val token: String? = null
)