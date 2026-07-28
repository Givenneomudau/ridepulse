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

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var name by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var confirmPassword by mutableStateOf("")
        private set

    var nameError by mutableStateOf<String?>(null)
        private set
    var emailError by mutableStateOf<String?>(null)
        private set
    var passwordError by mutableStateOf<String?>(null)
        private set
    var confirmPasswordError by mutableStateOf<String?>(null)
        private set

    var state by mutableStateOf<UiState<Unit>>(UiState.Idle)
        private set

    fun onNameChange(value: String) { name = value; nameError = null }
    fun onEmailChange(value: String) { email = value; emailError = null }
    fun onPasswordChange(value: String) { password = value; passwordError = null; confirmPasswordError = null }
    fun onConfirmPasswordChange(value: String) { confirmPassword = value; confirmPasswordError = null }

    fun register(onSuccess: () -> Unit) {
        nameError = Validators.nameError(name)
        emailError = Validators.emailError(email)
        passwordError = Validators.passwordError(password)
        confirmPasswordError = Validators.confirmPasswordError(password, confirmPassword)

        if (listOf(nameError, emailError, passwordError, confirmPasswordError).any { it != null }) return

        state = UiState.Loading
        viewModelScope.launch {
            authRepository.register(name, email, password)
                .onSuccess {
                    state = UiState.Success(Unit)
                    onSuccess()
                }
                .onFailure {
                    state = UiState.Error(it.message ?: "Registration failed. Please try again.")
                }
        }
    }

    fun dismissError() {
        if (state is UiState.Error) state = UiState.Idle
    }
}
