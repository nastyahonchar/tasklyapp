package com.example.taskly.ui.auth

import app.cash.turbine.test
import com.example.taskly.ViewModelTest
import com.example.taskly.domain.common.ApiError
import com.example.taskly.domain.common.ApiResult
import com.example.taskly.domain.usecase.LoginUseCase
import com.example.taskly.domain.usecase.ValidatePasswordUseCase
import com.example.taskly.domain.usecase.ValidateUsernameUseCase
import com.example.taskly.domain.usecase.ValidationError
import com.example.taskly.fake.FakeAuthRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest

class AuthViewModelTest : ViewModelTest() {

    private val auth = FakeAuthRepository()

    private fun createViewModel() = AuthViewModel(
        validateUsername = ValidateUsernameUseCase(),
        validatePassword = ValidatePasswordUseCase(),
        login = LoginUseCase(auth),
    )

    private fun AuthViewModel.fill(username: String, password: String) {
        onIntent(AuthIntent.UsernameChanged(username))
        onIntent(AuthIntent.PasswordChanged(password))
    }

    @Test
    fun emptyFieldsShowValidationErrorsAndDoNotCallApi() = runTest {
        val viewModel = createViewModel()

        viewModel.onIntent(AuthIntent.SignIn)

        assertEquals(ValidationError.Empty, viewModel.state.value.usernameError)
        assertEquals(ValidationError.Empty, viewModel.state.value.passwordError)
        assertTrue(auth.loginCalls.isEmpty())
    }

    @Test
    fun tooShortValuesAreRejected() = runTest {
        val viewModel = createViewModel()
        viewModel.fill(username = "ab", password = "12345")

        viewModel.onIntent(AuthIntent.SignIn)

        assertEquals(ValidationError.TooShort, viewModel.state.value.usernameError)
        assertEquals(ValidationError.TooShort, viewModel.state.value.passwordError)
        assertTrue(auth.loginCalls.isEmpty())
    }

    @Test
    fun usernameWithForbiddenCharactersIsRejected() = runTest {
        val viewModel = createViewModel()
        viewModel.fill(username = "bad name!", password = "secret1")

        viewModel.onIntent(AuthIntent.SignIn)

        assertEquals(ValidationError.InvalidChars, viewModel.state.value.usernameError)
        assertNull(viewModel.state.value.passwordError)
    }

    @Test
    fun typingClearsTheFieldError() = runTest {
        val viewModel = createViewModel()
        viewModel.onIntent(AuthIntent.SignIn)

        viewModel.onIntent(AuthIntent.UsernameChanged("e"))

        assertNull(viewModel.state.value.usernameError)
        assertEquals(ValidationError.Empty, viewModel.state.value.passwordError)
    }

    @Test
    fun passwordVisibilityIsToggled() = runTest {
        val viewModel = createViewModel()

        viewModel.onIntent(AuthIntent.TogglePasswordVisibility)
        assertTrue(viewModel.state.value.isPasswordVisible)

        viewModel.onIntent(AuthIntent.TogglePasswordVisibility)
        assertFalse(viewModel.state.value.isPasswordVisible)
    }

    @Test
    fun successfulLoginNavigatesHomeWithTrimmedUsername() = runTest {
        val viewModel = createViewModel()
        viewModel.fill(username = "  emilys  ", password = "secret1")

        viewModel.effects.test {
            viewModel.onIntent(AuthIntent.SignIn)

            assertEquals(AuthEffect.NavigateToHome, awaitItem())
        }
        assertEquals(listOf("emilys" to "secret1"), auth.loginCalls)
    }

    @Test
    fun failedLoginShowsErrorAndStopsLoading() = runTest {
        auth.loginResult = ApiResult.Failure(ApiError.Network)
        val viewModel = createViewModel()
        viewModel.fill(username = "emilys", password = "secret1")

        viewModel.effects.test {
            viewModel.onIntent(AuthIntent.SignIn)

            assertEquals(AuthEffect.ShowError(ApiError.Network), awaitItem())
        }
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun loadingIsOnWhileRequestRunsAndSecondClickIsIgnored() = runTest {
        val gate = CompletableDeferred<Unit>()
        auth.loginGate = gate
        val viewModel = createViewModel()
        viewModel.fill(username = "emilys", password = "secret1")

        viewModel.state.test {
            assertFalse(awaitItem().isLoading)

            viewModel.onIntent(AuthIntent.SignIn)
            assertTrue(awaitItem().isLoading)

            viewModel.onIntent(AuthIntent.SignIn)
            gate.complete(Unit)

            assertEquals(AuthState(), awaitItem())
        }
        assertEquals(1, auth.loginCalls.size)
    }
}