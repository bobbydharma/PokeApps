package com.example.auth.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.auth.presentation.login.LoginScreen
import com.example.auth.presentation.register.RegisterScreen
import com.example.common.navigation.AuthRoutes
import com.example.common.navigation.RootGraph

fun NavGraphBuilder.authGraph(
    navController: NavController
) {
    navigation<RootGraph.AuthGraph>(startDestination = AuthRoutes.Login) {
        composable<AuthRoutes.Login> {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(RootGraph.MainGraph) {
                        popUpTo(RootGraph.AuthGraph) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(AuthRoutes.Register) {
                        popUpTo(AuthRoutes.Login) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<AuthRoutes.Register> {
            RegisterScreen(
                onNavigateToLogin = {
                    navController.navigate(AuthRoutes.Login) {
                        popUpTo(AuthRoutes.Register) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}
