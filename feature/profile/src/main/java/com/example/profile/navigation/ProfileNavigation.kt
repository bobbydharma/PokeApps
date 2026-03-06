package com.example.profile.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.common.navigation.HomeRoutes
import com.example.profile.presentation.profile.ProfileScreen

fun NavGraphBuilder.profileScreen(
    onLogout: () -> Unit
) {
    composable<HomeRoutes.Profile> {
        ProfileScreen(
            onLogoutSuccess = onLogout
        )
    }
}