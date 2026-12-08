package com.example.ucp2pam.data.repository

import com.example.ucp2pam.data.model.HewanRequest
import com.example.ucp2pam.data.remote.ApiService
import com.example.ucp2pam.data.remote.safeCall

class HewanRepository(private val api: ApiService) {
    suspend fun getAll() = safeCall { api.getAll() }
    suspend fun getById(id: Int) = safeCall { api.getById(id) }
    suspend fun create(req: HewanRequest) = safeCall { api.create(req) }
    suspend fun update(id: Int, req: HewanRequest) = safeCall { api.update(id, req) }
    suspend fun delete(id: Int) = safeCall { api.delete(id) }
}


