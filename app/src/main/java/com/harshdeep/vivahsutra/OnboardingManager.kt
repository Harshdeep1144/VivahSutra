package com.harshdeep.vivahsutra

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class OnboardingManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("vivahsutra_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val ONBOARDING_COMPLETED = "onboarding_completed"
    }

    /**
     * Checks if the user has completed the onboarding flow.
     * @return `true` if completed, `false` otherwise.
     */
    fun isOnboardingCompleted(): Boolean {
        return prefs.getBoolean(ONBOARDING_COMPLETED, false)
    }

    /**
     * Sets the onboarding flow as completed.
     */
    fun setOnboardingCompleted() {
        prefs.edit { putBoolean(ONBOARDING_COMPLETED, true) }
    }
}