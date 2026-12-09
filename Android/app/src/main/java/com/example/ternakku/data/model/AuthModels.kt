package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

/**
 * Request body untuk POST /api/v1/auth/register
 * Validasi backend: username >= 3 char (tanpa spasi), email valid, password >= 8 char.
 */
data class RegisterRequest(
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

/**
 * Request body untuk POST /api/v1/auth/login
 */
data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

/**
 * Data user yang dikembalikan oleh endpoint auth (tabel Account)
 */
data class UserDto(
    @SerializedName("id") val id: String,
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String? = null
)

/**
 * Response dari POST /api/v1/auth/register
 */
data class RegisterResponse(
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: UserDto? = null
)

/**
 * Response dari POST /api/v1/auth/login
 * Mengembalikan JWT [token] dan data [user]
 */
data class LoginResponse(
    @SerializedName("message") val message: String,
    @SerializedName("token") val token: String,
    @SerializedName("user") val user: UserDto
)

/**
 * Representasi umum response error dari backend (Express / express-validator)
 */
data class ApiErrorResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("errors") val errors: List<ValidationError>? = null
)

data class ValidationError(
    @SerializedName("msg") val msg: String? = null,
    @SerializedName("path") val path: String? = null
)
