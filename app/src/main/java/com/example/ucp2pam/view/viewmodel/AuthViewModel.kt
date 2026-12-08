package com.example.ucp2pam.view.viewmodel


import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.remote.ApiException
import com.example.ucp2pam.data.repository.AuthRepository
import com.example.ucp2pam.view.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repo: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _loginState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val loginState: StateFlow<UiState<Unit>> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val registerState: StateFlow<UiState<Unit>> = _registerState.asStateFlow()

    val username: StateFlow<String?> = tokenManager.username
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Dipakai untuk auto-login: true jika token tersimpan. */
    suspend fun isLoggedIn(): Boolean = !tokenManager.token.first().isNullOrEmpty()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = UiState.Error("Email dan password wajib diisi")
            return
        }
        viewModelScope.launch {
            _loginState.value = UiState.Loading
            repo.login(email, password)
                .onSuccess { _loginState.value = UiState.Success(Unit) }
                .onFailure {
                    _loginState.value = UiState.Error(
                        it.message ?: "Login gagal",
                        (it as? ApiException)?.code ?: 0
                    )
                }
        }
    }

    fun register(username: String, email: String, password: String) {
        val error = when {
            username.isBlank() || email.isBlank() || password.isBlank() -> "Semua field wajib diisi"
            username.length < 3 -> "Username minimal 3 karakter"
            username.contains(" ") -> "Username tidak boleh mengandung spasi"
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Format email salah"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
        if (error != null) {
            _registerState.value = UiState.Error(error)
            return
        }
        viewModelScope.launch {
            _registerState.value = UiState.Loading
            repo.register(username, email, password)
                .onSuccess { _registerState.value = UiState.Success(Unit) }
                .onFailure { _registerState.value = UiState.Error(it.message ?: "Registrasi gagal") }
        }
    }

    fun resetLogin() { _loginState.value = UiState.Idle }
    fun resetRegister() { _registerState.value = UiState.Idle }

    fun logout() {
        viewModelScope.launch { repo.logout() }
    }
}
