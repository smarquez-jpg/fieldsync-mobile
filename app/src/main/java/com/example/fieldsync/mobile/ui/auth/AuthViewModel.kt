package com.example.fieldsync.mobile.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fieldsync.mobile.data.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
): ViewModel(){
    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) = _uiState.update {it.copy(email = email, error = null)}
    fun onPasswordChange(password: String) = _uiState.update { it.copy(password = password, error = null) }

    fun login() {
        val state = _uiState.value

        if(state.email.isBlank() or state.password.isBlank()) {
            _uiState.update { it.copy(error = "Email and password are required") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            authRepository.login(email = state.email.trim(), password = state.password)
                .onSuccess { _uiState.update { it.copy(loggedIn = true, isLoading = false) } }
                .onFailure {error -> _uiState.update { it.copy(isLoading = false, error = error.toMessage()) } }
        }
    }

    private fun Throwable.toMessage(): String = when(this) {
        is HttpException -> if (code() == 401) "Invalid email or password" else "Server error (${code()})"
        is IOException -> "Network error — check your connection"
        else -> message ?: "Something went wrong"
    }
}