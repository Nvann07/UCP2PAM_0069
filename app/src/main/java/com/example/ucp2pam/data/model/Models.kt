package com.example.ucp2pam.data.model

data class RegisterRequest(val username: String, val email: String, val password: String)
data class LoginRequest(val email: String, val password: String)

data class UserDto(val id: String, val username: String)
data class LoginResponse(val message: String, val token: String, val user: UserDto)
data class RegisterResponse(val message: String)

data class Hewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggal_lahir: String? = null,
    val harga: Int = 0,
    val status: String = "tersedia"
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String,
    val harga: Int,
    val status: String
)

data class HewanListResponse(val success: Boolean, val message: String, val data: List<Hewan>)
data class HewanResponse(val success: Boolean, val message: String, val data: Hewan)
data class MessageResponse(val success: Boolean?, val message: String)
