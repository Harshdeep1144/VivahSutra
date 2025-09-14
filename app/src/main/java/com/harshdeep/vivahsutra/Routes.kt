package com.harshdeep.vivahsutra

object Routes {
    const val SIGNUP_SCREEN = "signup"
    const val LOGIN_SCREEN = "login"
    const val MAIN_SCREEN = "main"

    // Bottom nav screens
    const val HOME_SCREEN = "home"
    const val PROFILE_SCREEN = "profile"
    const val CARD_SCREEN = "cards"

    // Home navigation targets
    const val CHECKLIST_SCREEN = "checklist"
    const val BUDGET_SCREEN = "budget"
    const val INVITE_SCREEN = "invite"

    // Add these new routes for the onboarding flow
    const val ONBOARDING_SCREEN_1 = "onboarding_screen_1"
    const val ONBOARDING_SCREEN_2 = "onboarding_screen_2/{brideName}/{groomName}/{weddingDate}"

    const val VENUE_SCREEN = "venue"
}
