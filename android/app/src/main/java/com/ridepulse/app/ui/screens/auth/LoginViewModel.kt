package com.ridepulse.app.ui.screens.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridepulse.app.data.repository.AuthRepository
import com.ridepulse.app.util.UiState
import com.ridepulse.app.util.Validators
import kotlinx.coroutines.launch

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var emailError by mutableStateOf<String?>(null)
        private set
    var passwordError by mutableStateOf<String?>(null)
        private set
    var state by mutableStateOf<UiState<Unit>>(UiState.Idle)
        private set

    fun onEmailChange(value: String) {
        email = value
        emailError = null
    }

    fun onPasswordChange(value: String) {
        password = value
        passwordError = null
    }

    fun login(onSuccess: () -> Unit) {
        emailError = Validators.emailError(email)
        passwordError = if (password.isBlank()) "Password is required" else null
        if (emailError != null || passwordError != null) return

        state = UiState.Loading
        viewModelScope.launch {
            val result = authRepository.login(email, password)
            result.onSuccess {
                state = UiState.Success(Unit)
                onSuccess()
            }.onFailure {
                state = UiState.Error(it.message ?: "Login failed. Please try again.")
            }
        }
    }

    fun dismissError() {
        if (state is UiState.Error) state = UiState.Idle
    }
}
