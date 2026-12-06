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
