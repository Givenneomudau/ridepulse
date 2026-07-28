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
class RegisterViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: RegisterViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        authRepository = mockk()
        viewModel = RegisterViewModel(authRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `mismatched passwords block submission before hitting the network`() = runTest {
        viewModel.onNameChange("Jane Doe")
        viewModel.onEmailChange("jane@example.com")
        viewModel.onPasswordChange("SuperSecret123")
        viewModel.onConfirmPasswordChange("DifferentPass1")

        var successCalled = false
        viewModel.register { successCalled = true }

        assertEquals("Passwords do not match", viewModel.confirmPasswordError)
        assertTrue(!successCalled)
    }

    @Test
    fun `duplicate email surfaces the server's 409 error message`() = runTest {
        coEvery {
            authRepository.register("Jane Doe", "jane@example.com", "SuperSecret123")
        } returns Result.failure(ApiException("An account with this email already exists."))

        viewModel.onNameChange("Jane Doe")
        viewModel.onEmailChange("jane@example.com")
        viewModel.onPasswordChange("SuperSecret123")
        viewModel.onConfirmPasswordChange("SuperSecret123")

        viewModel.register {}
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state
        assertTrue(state is UiState.Error)
        assertEquals("An account with this email already exists.", (state as UiState.Error).message)
    }

    @Test
    fun `valid registration succeeds and reaches Success state`() = runTest {
        val fakeAuth = AuthResponse(token = "fake-jwt", user = User("u2", "Jane Doe", "jane@example.com"))
        coEvery {
            authRepository.register("Jane Doe", "jane@example.com", "SuperSecret123")
        } returns Result.success(fakeAuth)

        viewModel.onNameChange("Jane Doe")
        viewModel.onEmailChange("jane@example.com")
        viewModel.onPasswordChange("SuperSecret123")
        viewModel.onConfirmPasswordChange("SuperSecret123")

        var successCalled = false
        viewModel.register { successCalled = true }
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.state is UiState.Success)
        assertTrue(successCalled)
    }
}
