package com.example.sanitara

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.sanitara.presentation.screen.AuthScreen
import com.example.sanitara.presentation.screen.HomeScreen
import com.example.sanitara.presentation.screen.AddSurveyScreen

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Auth : Screen("auth")
    object Home : Screen("home")
    object AddSurvey : Screen("add_survey")
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }
        
        composable(Screen.Onboarding.route) {
            OnboardingScreen(navController)
        }
        
        composable(Screen.Auth.route) {
            AuthScreen(navController)
        }
        
        composable(Screen.Home.route) {
            HomeScreen(navController)
        }
        
        composable(Screen.AddSurvey.route) {
            AddSurveyScreen(navController)
        }
    }
}
