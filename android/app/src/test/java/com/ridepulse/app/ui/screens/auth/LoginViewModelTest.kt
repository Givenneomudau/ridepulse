package com.ridepulse.app.ui.screens.auth

import com.ridepulse.app.data.model.AuthResponse
import com.ridepulse.app.data.model.User
import com.ridepulse.app.data.network.ApiException
import com.ridepulse.app.data.repository.AuthRepository
import com.ridepulse.app.util.UiState
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        authRepository = mockk()
        viewModel = LoginViewModel(authRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login with blank fields shows validation errors and never calls the repository`() = runTest {
        viewModel.onEmailChange("")
        viewModel.onPasswordChange("")

        var successCalled = false
        viewModel.login { successCalled = true }

        assertEquals("Email is required", viewModel.emailError)
        assertEquals("Password is required", viewModel.passwordError)
        assertTrue(!successCalled)
    }

    @Test
    fun `successful login updates state to Success and invokes callback`() = runTest {
        val fakeAuth = AuthResponse(token = "fake-jwt", user = User("u1", "Jane Doe", "jane@example.com"))
        coEvery { authRepository.login("jane@example.com", "SuperSecret123") } returns Result.success(fakeAuth)

        viewModel.onEmailChange("jane@example.com")
        viewModel.onPasswordChange("SuperSecret123")

        var successCalled = false
        viewModel.login { successCalled = true }
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.state is UiState.Success)
        assertTrue(successCalled)
    }

    @Test
    fun `failed login surfaces the server error message and does not invoke callback`() = runTest {
        coEvery { authRepository.login("jane@example.com", "WrongPass1") } returns
            Result.failure(ApiException("Invalid email or password."))

        viewModel.onEmailChange("jane@example.com")
        viewModel.onPasswordChange("WrongPass1")

        var successCalled = false
        viewModel.login { successCalled = true }
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state
        assertTrue(state is UiState.Error)
        assertEquals("Invalid email or password.", (state as UiState.Error).message)
        assertTrue(!successCalled)
    }
}
