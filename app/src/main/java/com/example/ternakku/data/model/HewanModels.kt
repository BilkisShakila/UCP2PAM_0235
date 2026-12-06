package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

// Model utama objek Hewan sesuai tabel database
data class Hewan(
    @SerializedName("id")
    val id: Int,

    @SerializedName("nama")
    val nama: String,

    @SerializedName("jenis")
    val jenis: String,

    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,

    @SerializedName("harga")
    val harga: Int,

    @SerializedName("status")
    val status: String = "tersedia"
)

// Request untuk Tambah (POST) dan Edit (PUT) Hewan
data class HewanRequest(
    @SerializedName("nama")
    val nama: String,

    @SerializedName("jenis")
    val jenis: String,

    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,

    @SerializedName("harga")
    val harga: Int,

    @SerializedName("status")
    val status: String
)

// Response untuk GET semua data hewan (List)
data class HewanListResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: List<Hewan> = emptyList()
)

// Response untuk GET detail, POST, dan PUT (1 objek Hewan)
data class HewanSingleResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: Hewan? = null
)

// Response untuk DELETE atau pesan umum
data class BaseResponse(
    @SerializedName("success")
    val success: Boolean = false,

    @SerializedName("message")
    val message: String
)