package com.harshdeep.vivahsutra

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.harshdeep.vivahsutra.ui.theme.VivahSutraTheme

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val onboardingManager = remember { OnboardingManager(context) }
    val userViewModel: UserViewModel = viewModel()

    val startDestination = when {
        FirebaseAuth.getInstance().currentUser != null -> {
            if (onboardingManager.isOnboardingCompleted()) Routes.MAIN_SCREEN
            else Routes.ONBOARDING_SCREEN_1
        }
        else -> Routes.LOGIN_SCREEN
    }

    NavHost(navController = navController, startDestination) {

        // Authentication Screens
        composable(Routes.LOGIN_SCREEN) {
            LoginScreen(
                onLoginClicked = {
                    navController.navigate(Routes.ONBOARDING_SCREEN_1) {
                        popUpTo(Routes.LOGIN_SCREEN) { inclusive = true }
                    }
                },
                onSignUpClicked = { navController.navigate(Routes.SIGNUP_SCREEN) },
                navController = navController
            )
        }

        composable(Routes.SIGNUP_SCREEN) {
            SignUpScreen(
                onSignUpClicked = { navController.navigate(Routes.LOGIN_SCREEN) },
                onLoginClicked = { navController.navigate(Routes.LOGIN_SCREEN) }
            )
        }

        // Onboarding Screens
        composable(Routes.ONBOARDING_SCREEN_1) {
            OnboardingScreen1(
                viewModel = userViewModel,
                onContinueClicked = { navController.navigate(Routes.ONBOARDING_SCREEN_2) }
            )
        }

        composable(Routes.ONBOARDING_SCREEN_2) {
            OnboardingScreen2(
                viewModel = userViewModel,
                onNextClicked = {
                    onboardingManager.setOnboardingCompleted()
                    navController.navigate(Routes.MAIN_SCREEN) {
                        popUpTo(Routes.ONBOARDING_SCREEN_1) { inclusive = true }
                    }
                },
                onSkipClicked = {
                    onboardingManager.setOnboardingCompleted()
                    navController.navigate(Routes.MAIN_SCREEN) {
                        popUpTo(Routes.ONBOARDING_SCREEN_1) { inclusive = true }
                    }
                }
            )
        }

        // Main App Screens with Bottom Navigation
        composable(Routes.MAIN_SCREEN) {
            val innerNavController = rememberNavController()
            val bottomScreens = listOf(
                Routes.CARD_SCREEN,
                Routes.HOME_SCREEN,
                Routes.PROFILE_SCREEN
            )

            VivahSutraTheme {
                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        // Professional Bottom Navigation Bar
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .shadow(
                                    elevation = 12.dp,
                                    shape = RoundedCornerShape(24.dp),
                                    ambientColor = Color.Black.copy(alpha = 0.1f),
                                    spotColor = Color.Black.copy(alpha = 0.1f)
                                ),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.Transparent
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            NavigationBar(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                                    .clip(RoundedCornerShape(24.dp)),
                                containerColor = Color.Transparent,
                                tonalElevation = 0.dp
                            ) {
                                val navBackStackEntry by innerNavController.currentBackStackEntryAsState()
                                val currentRoute = navBackStackEntry?.destination?.route

                                bottomScreens.forEach { screen ->
                                    val (selectedIcon, unselectedIcon) = when (screen) {
                                        Routes.CARD_SCREEN -> Icons.Filled.CardGiftcard to Icons.Outlined.CardGiftcard
                                        Routes.PROFILE_SCREEN -> Icons.Filled.Person to Icons.Outlined.Person
                                        Routes.HOME_SCREEN -> Icons.Filled.Home to Icons.Outlined.Home
                                        else -> Icons.Filled.Home to Icons.Outlined.Home
                                    }

                                    val title = when (screen) {
                                        Routes.CARD_SCREEN -> "Cards"
                                        Routes.HOME_SCREEN -> "Home"
                                        Routes.PROFILE_SCREEN -> "Profile"
                                        else -> screen.replaceFirstChar { it.uppercase() }
                                    }

                                    val isSelected = if (screen == Routes.HOME_SCREEN) {
                                        currentRoute == Routes.HOME_SCREEN || currentRoute == Routes.VENUE_SCREEN
                                    } else {
                                        currentRoute == screen
                                    }

                                    NavigationBarItem(
                                        icon = {
                                            Icon(
                                                imageVector = if (isSelected) selectedIcon else unselectedIcon,
                                                contentDescription = title,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = title,
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                            )
                                        },
                                        selected = isSelected,
                                        onClick = {
                                            when (screen) {
                                                Routes.HOME_SCREEN -> {
                                                    if (currentRoute == Routes.VENUE_SCREEN) {
                                                        innerNavController.popBackStack(Routes.HOME_SCREEN, inclusive = false)
                                                    } else if (currentRoute != Routes.HOME_SCREEN) {
                                                        innerNavController.navigate(Routes.HOME_SCREEN) {
                                                            popUpTo(Routes.HOME_SCREEN) { inclusive = true }
                                                        }
                                                    }
                                                }
                                                else -> {
                                                    innerNavController.navigate(screen) {
                                                        popUpTo(Routes.HOME_SCREEN) { saveState = true }
                                                        launchSingleTop = true
                                                        restoreState = true
                                                    }
                                                }
                                            }
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Color(0xFF914E75),
                                            unselectedIconColor = Color(0xFF6B7280),
                                            selectedTextColor = Color(0xFF914E75),
                                            unselectedTextColor = Color(0xFF6B7280),
                                            indicatorColor = Color(0xFF914E75).copy(alpha = 0.12f)
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { padding ->
                    NavHost(
                        navController = innerNavController,
                        startDestination = Routes.HOME_SCREEN,
                        modifier = Modifier.padding(padding)
                    ) {
                        composable(Routes.HOME_SCREEN) {
                            HomeScreen(
                                viewModel = userViewModel,
                                onVenueClicked = {
                                    innerNavController.navigate(Routes.VENUE_SCREEN)
                                },
                                onChecklistClicked = {
                                    innerNavController.navigate(Routes.CHECKLIST_SCREEN)
                                },
                                onBudgetClicked = {
                                    innerNavController.navigate(Routes.BUDGET_SCREEN)
                                },
                                onInviteClicked = {
                                    innerNavController.navigate(Routes.INVITE_SCREEN)
                                }
                            )
                        }
                        composable(Routes.PROFILE_SCREEN) {
                            ProfileScreen(
                                viewModel = userViewModel,
                                onLogoutClicked = {
                                    userViewModel.logout()
                                    navController.navigate(Routes.LOGIN_SCREEN) {
                                        popUpTo(Routes.MAIN_SCREEN) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(Routes.CARD_SCREEN) {
                            CardScreen()
                        }
                        composable(Routes.VENUE_SCREEN) {
                            VenueScreen(
                                onBackClicked = {
                                    innerNavController.popBackStack()
                                }
                            )
                        }
                        composable(Routes.CHECKLIST_SCREEN) {
                            ChecklistScreen(viewModel = userViewModel)
                        }
                        composable(Routes.BUDGET_SCREEN) {
                            BudgetScreen(viewModel = userViewModel)
                        }
                        composable(Routes.INVITE_SCREEN) {
                            InviteScreen()
                        }
                    }
                }
            }
        }
    }
}