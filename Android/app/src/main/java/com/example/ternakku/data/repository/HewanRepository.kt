package com.example.ternakku.data.repository

import com.example.ternakku.data.model.ApiErrorResponse
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService
import com.google.gson.Gson

/**
 * Repository untuk operasi CRUD data Katalog Hewan.
 * Seluruh endpoint membutuhkan JWT token valid (otomatis disisipkan oleh AuthInterceptor).
 */
class HewanRepository(private val apiService: ApiService) {

    suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            val response = apiService.getAllHewan()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception(parseErrorMessage(response.code(), response.errorBody()?.string(), "Gagal mengambil data hewan")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage ?: "Periksa server API"}"))
        }
    }

    suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val response = apiService.getHewanById(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseErrorMessage(response.code(), response.errorBody()?.string(), "Data hewan tidak ditemukan")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage ?: "Periksa server API"}"))
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.createHewan(request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseErrorMessage(response.code(), response.errorBody()?.string(), "Gagal menambahkan data hewan")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage ?: "Periksa server API"}"))
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.updateHewan(id, request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseErrorMessage(response.code(), response.errorBody()?.string(), "Gagal memperbarui data hewan")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage ?: "Periksa server API"}"))
        }
    }

    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                Result.failure(Exception(parseErrorMessage(response.code(), response.errorBody()?.string(), "Gagal menghapus data hewan")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage ?: "Periksa server API"}"))
        }
    }

    private fun parseErrorMessage(code: Int, errorBody: String?, fallback: String): String {
        if (code == 401 || code == 403) {
            return "Sesi berakhir atau tidak terautentikasi. Silakan login kembali."
        }
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            val parsed = Gson().fromJson(errorBody, ApiErrorResponse::class.java)
            when {
                !parsed.message.isNullOrBlank() -> parsed.message
                !parsed.errors.isNullOrEmpty() -> parsed.errors.mapNotNull { it.msg }.joinToString("\n")
                else -> fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }
}
