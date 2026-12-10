package com.example.ucp2pam.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.modeldata.ErrorResponse
import com.example.ucp2pam.modeldata.LoginRequest
import com.example.ucp2pam.modeldata.RegisterRequest
import com.example.ucp2pam.repositori.RepositoryKatalog
import com.example.ucp2pam.repositori.TokenManager
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class LoginSuccess(val message: String) : AuthUiState
    data class RegisterSuccess(val message: String) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class LoginViewModel(
    private val repositoryKatalog: RepositoryKatalog,
    private val tokenManager: TokenManager
) : ViewModel() {

    var username by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var isRegisterMode by mutableStateOf(false)
    var authUiState: AuthUiState by mutableStateOf(AuthUiState.Idle)
        private set

    private val jsonParser = Json { ignoreUnknownKeys = true }

    fun isSudahLogin(): Boolean = !tokenManager.getToken().isNullOrEmpty()

    fun toggleMode() {
        isRegisterMode = !isRegisterMode
        authUiState = AuthUiState.Idle
    }

    fun resetState() {
        authUiState = AuthUiState.Idle
    }

    fun login() {
        if (email.isBlank() || password.isBlank()) {
            authUiState = AuthUiState.Error("Email dan password wajib diisi")
            return
        }
        viewModelScope.launch {
            authUiState = AuthUiState.Loading
            try {
                val response = repositoryKatalog.login(LoginRequest(email.trim(), password))
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    tokenManager.saveSession(
                        token = body.token,
                        username = body.user?.username ?: email
                    )
                    authUiState = AuthUiState.LoginSuccess(body.message)
                } else {
                    val errMsg = parseError(response.errorBody()?.string())
                    authUiState = AuthUiState.Error(errMsg)
                }
            } catch (e: Exception) {
                authUiState = AuthUiState.Error("Gagal terhubung ke server: ${e.localizedMessage}")
            }
        }
    }

    fun register() {
        if (username.length < 3 || username.contains(" ")) {
            authUiState = AuthUiState.Error("Username minimal 3 karakter dan tanpa spasi")
            return
        }
        if (email.isBlank() || !email.contains("@")) {
            authUiState = AuthUiState.Error("Format email tidak valid")
            return
        }
        if (password.length < 8) {
            authUiState = AuthUiState.Error("Password minimal 8 karakter")
            return
        }
        viewModelScope.launch {
            authUiState = AuthUiState.Loading
            try {
                val response = repositoryKatalog.register(
                    RegisterRequest(username.trim(), email.trim(), password)
                )
                if (response.isSuccessful) {
                    isRegisterMode = false
                    password = ""
                    authUiState = AuthUiState.RegisterSuccess("Registrasi berhasil! Silakan login.")
                } else {
                    val errMsg = parseError(response.errorBody()?.string())
                    authUiState = AuthUiState.Error(errMsg)
                }
            } catch (e: Exception) {
                authUiState = AuthUiState.Error("Gagal terhubung ke server: ${e.localizedMessage}")
            }
        }
    }

    private fun parseError(raw: String?): String {
        if (raw.isNullOrBlank()) return "Permintaan ditolak server"
        return try {
            jsonParser.decodeFromString<ErrorResponse>(raw).message
        } catch (_: Exception) {
            "Gagal memproses permintaan (400/401)"
        }
    }
}