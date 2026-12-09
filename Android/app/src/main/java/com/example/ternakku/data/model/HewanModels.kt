package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

/**
 * Model data Hewan (sesuai tabel Hewan pada Sequelize backend)
 * status: "tersedia" atau "terjual"
 * tanggalLahir: format "YYYY-MM-DD" (nullable)
 */
data class Hewan(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("nama") val nama: String = "",
    @SerializedName("jenis") val jenis: String = "",
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    @SerializedName("harga") val harga: Int = 0,
    @SerializedName("status") val status: String = "tersedia",
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null
)

/**
 * Request body untuk POST /api/v1/hewan dan PUT /api/v1/hewan/{id}
 */
data class HewanRequest(
    @SerializedName("nama") val nama: String,
    @SerializedName("jenis") val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    @SerializedName("harga") val harga: Int,
    @SerializedName("status") val status: String = "tersedia"
)

/**
 * Response untuk GET /api/v1/hewan
 */
data class HewanListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: List<Hewan> = emptyList()
)

/**
 * Response untuk GET /api/v1/hewan/{id}, POST /api/v1/hewan, PUT /api/v1/hewan/{id}
 */
data class HewanSingleResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: Hewan? = null
)

/**
 * Response untuk DELETE /api/v1/hewan/{id}
 */
data class MessageResponse(
    @SerializedName("success") val success: Boolean = true,
    @SerializedName("message") val message: String = ""
)
