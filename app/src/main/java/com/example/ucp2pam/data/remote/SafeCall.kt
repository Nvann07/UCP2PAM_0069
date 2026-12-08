package com.example.ucp2pam.data.remote

import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

class ApiException(val code: Int, message: String) : Exception(message)

/** Membaca pesan error dari backend: field "message" atau array "errors" (express-validator). */
fun <T> Response<T>.errorMessage(): String = try {
    val json = JSONObject(errorBody()?.string().orEmpty())
    when {
        json.has("message") -> json.getString("message")
        json.has("errors") -> {
            val arr = json.getJSONArray("errors")
            (0 until arr.length()).joinToString("\n") { arr.getJSONObject(it).optString("msg") }
        }
        else -> "Terjadi kesalahan (kode ${code()})"
    }
} catch (e: Exception) {
    "Terjadi kesalahan (kode ${code()})"
}

/** Membungkus panggilan API: menangani error HTTP dan error jaringan di satu tempat. */
suspend fun <T> safeCall(block: suspend () -> Response<T>): Result<T> = try {
    val response = block()
    val body = response.body()
    if (response.isSuccessful && body != null) {
        Result.success(body)
    } else {
        Result.failure(ApiException(response.code(), response.errorMessage()))
    }
} catch (e: IOException) {
    Result.failure(ApiException(0, "Tidak dapat terhubung ke server. Periksa koneksi dan pastikan backend berjalan."))
} catch (e: Exception) {
    Result.failure(ApiException(0, e.message ?: "Terjadi kesalahan"))
}
