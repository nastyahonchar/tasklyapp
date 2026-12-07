package com.example.taskly.ui.onboarding

import app.cash.turbine.test
import com.example.taskly.ViewModelTest
import com.example.taskly.domain.usecase.SetOnboardingCompletedUseCase
import com.example.taskly.fake.FakeOnboardingRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

class OnboardingViewModelTest : ViewModelTest() {

    private val repository = FakeOnboardingRepository(completed = false)

    private fun createViewModel() = OnboardingViewModel(SetOnboardingCompletedUseCase(repository))

    @Test
    fun finishSavesFlagAndNavigatesToAuth() = runTest {
        val viewModel = createViewModel()

        viewModel.effects.test {
            viewModel.onIntent(OnboardingIntent.Finish)

            assertEquals(OnboardingEffect.NavigateToAuth, awaitItem())
        }
        assertTrue(repository.completed)
    }

    @Test
    fun savingFlagIsOffAfterFinish() = runTest {
        val viewModel = createViewModel()

        viewModel.onIntent(OnboardingIntent.Finish)
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isSaving)
    }
}