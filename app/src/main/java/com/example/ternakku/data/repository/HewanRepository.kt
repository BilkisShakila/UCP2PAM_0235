package com.example.ternakku.data.repository

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.network.ApiService
import org.json.JSONObject

class HewanRepository(private val apiService: ApiService) {

    suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            val response = apiService.getAllHewan()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string(), "Gagal memuat data hewan")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
    }

    suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val response = apiService.getHewanById(id)
            val hewan = response.body()?.data
            if (response.isSuccessful && hewan != null) {
                Result.success(hewan)
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string(), "Data hewan tidak ditemukan")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<String> {
        return try {
            val response = apiService.createHewan(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string(), "Gagal menambah data hewan")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<String> {
        return try {
            val response = apiService.updateHewan(id, request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string(), "Gagal memperbarui data hewan")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string(), "Gagal menghapus data hewan")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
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