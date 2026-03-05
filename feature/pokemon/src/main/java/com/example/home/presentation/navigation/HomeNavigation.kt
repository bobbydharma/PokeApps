package com.example.home.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.common.navigation.HomeRoutes
import com.example.pokeapps.feature.home.presentation.HomeScreen

fun NavGraphBuilder.homeScreen(
    onPokemonClick: (String) -> Unit
) {
    composable<HomeRoutes.Home> {
        HomeScreen(onPokemonClick = onPokemonClick)
    }
}
