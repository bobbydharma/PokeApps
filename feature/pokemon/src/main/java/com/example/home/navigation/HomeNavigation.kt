package com.example.home.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.common.navigation.HomeRoutes
import com.example.home.presentation.home.HomeScreen

fun NavGraphBuilder.homeScreen(
    onPokemonClick: (String) -> Unit
) {
    composable<HomeRoutes.Home> {
        HomeScreen(onPokemonClick = onPokemonClick)
    }
}
