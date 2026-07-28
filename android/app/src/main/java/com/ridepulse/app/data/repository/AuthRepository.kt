package com.ridepulse.app.data.repository

import com.ridepulse.app.data.local.TokenManager
import com.ridepulse.app.data.model.AuthResponse
import com.ridepulse.app.data.model.LoginRequest
import com.ridepulse.app.data.model.RegisterRequest
import com.ridepulse.app.data.network.ApiService
import com.ridepulse.app.data.network.safeApiCall

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun register(name: String, email: String, password: String): Result<AuthResponse> =
        safeApiCall { api.register(RegisterRequest(name.trim(), email.trim().lowercase(), password)) }
            .onSuccess { persistSession(it) }

    suspend fun login(email: String, password: String): Result<AuthResponse> =
        safeApiCall { api.login(LoginRequest(email.trim().lowercase(), password)) }
            .onSuccess { persistSession(it) }

    fun logout() = tokenManager.clear()

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    fun currentUserName(): String? = tokenManager.getName()
    fun currentUserEmail(): String? = tokenManager.getEmail()

    private fun persistSession(auth: AuthResponse) {
        tokenManager.saveSession(auth.token, auth.user.id, auth.user.name, auth.user.email)
    }
}
