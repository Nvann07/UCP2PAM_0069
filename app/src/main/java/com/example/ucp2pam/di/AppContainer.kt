package com.example.ucp2pam.di

import android.content.Context
import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.remote.RetrofitClient
import com.example.ucp2pam.data.repository.AuthRepository
import com.example.ucp2pam.data.repository.HewanRepository

class AppContainer(context: Context) {
    val tokenManager = TokenManager(context.applicationContext)
    private val api = RetrofitClient.create(tokenManager)
    val authRepository = AuthRepository(api, tokenManager)
    val hewanRepository = HewanRepository(api)
}
