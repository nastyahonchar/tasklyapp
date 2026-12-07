package com.example.taskly.fake

import com.example.taskly.domain.repository.OnboardingRepository

class FakeOnboardingRepository(var completed: Boolean = false) : OnboardingRepository {

    override fun isOnboardingCompleted(): Boolean = completed

    override fun setOnboardingCompleted(completed: Boolean) {
        this.completed = completed
    }
}