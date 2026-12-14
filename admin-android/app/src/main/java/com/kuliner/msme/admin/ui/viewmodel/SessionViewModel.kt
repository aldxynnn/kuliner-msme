package com.kuliner.msme.admin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kuliner.msme.admin.data.api.ApiService
import com.kuliner.msme.admin.data.api.TokenSessionStore
import com.kuliner.msme.admin.data.model.LoginRequest
import com.kuliner.msme.admin.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionUiState(
    val isLoggingIn: Boolean = false,
    val loginError: String? = null,
    val currentUser: User? = null,
    val isLoadingProfile: Boolean = false
)

class SessionViewModel(
    private val api: ApiService,
    private val tokenStore: TokenSessionStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(SessionUiState())
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    fun clearLoginError() {
        _uiState.update { it.copy(loginError = null) }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(loginError = "Email dan kata sandi wajib diisi.") }
            return
        }
        if (_uiState.value.isLoggingIn) return

        _uiState.update { it.copy(isLoggingIn = true, loginError = null) }
        viewModelScope.launch {
            try {
                val response = api.login(LoginRequest(email.trim(), password.trim()))
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    tokenStore.saveToken(body.token)
                    tokenStore.saveUserEmail(body.user.email)
                    _uiState.update {
                        it.copy(
                            isLoggingIn = false,
                            loginError = null,
                            currentUser = body.user
                        )
                    }
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoggingIn = false,
                            loginError = "Email atau kata sandi belum cocok."
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoggingIn = false,
                        loginError = "Tidak bisa terhubung ke server. Cek koneksi internet dulu."
                    )
                }
            }
        }
    }

    fun loadCurrentUser() {
        _uiState.update { it.copy(isLoadingProfile = true) }
        viewModelScope.launch {
            try {
                val response = api.getMe()
                if (response.isSuccessful && response.body() != null) {
                    _uiState.update { it.copy(currentUser = response.body(), isLoadingProfile = false) }
                } else {
                    _uiState.update { it.copy(isLoadingProfile = false) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoadingProfile = false) }
            }
        }
    }
}
