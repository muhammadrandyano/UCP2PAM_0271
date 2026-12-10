package com.example.ternakku.data

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val message: String? = null,
    val token: String? = null,
    val data: TokenData? = null
) {
    fun extractToken(): String? = token ?: data?.token
}

data class TokenData(
    val token: String? = null
)

data class HewanListResponse(
    val message: String? = null,
    val data: List<HewanItem>? = null
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    val umur: Int? = null,
    val status: String? = null,
    val harga: Int? = null,
    val tanggal_lahir: String? = null
)

data class HewanItem(
    val id: Int = 0,
    @SerializedName("nama_hewan", alternate = ["nama"])
    val nama: String? = null,
    @SerializedName("jenis_hewan", alternate = ["jenis", "kategori"])
    val jenis: String? = null,
    val umur: Int? = null,
    val status: String? = null,
    val harga: Int? = null,
    val tanggal_lahir: String? = null
)
