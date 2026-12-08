package com.example.ucp2pam.data.repository

import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.model.*
import com.example.ucp2pam.data.remote.ApiService
import com.example.ucp2pam.data.remote.safeCall

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Result<LoginResponse> {
        val result = safeCall { api.login(LoginRequest(email.trim().lowercase(), password)) }
        result.onSuccess { tokenManager.save(it.token, it.user.username) }
        return result
    }

    suspend fun register(username: String, email: String, password: String) =
        safeCall { api.register(RegisterRequest(username.trim(), email.trim().lowercase(), password)) }

    suspend fun logout() = tokenManager.clear()
}
