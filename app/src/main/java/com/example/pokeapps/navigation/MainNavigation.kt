package com.example.pokeapps.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.common.navigation.HomeRoutes
import com.example.common.navigation.RootGraph
import com.example.pokeapps.presentation.MainScreen

fun NavGraphBuilder.mainScreen(
    navController: NavController
){
    composable<RootGraph.MainGraph> {
        MainScreen(
            onLogout = {
                navController.navigate(RootGraph.AuthGraph) {
                    popUpTo(RootGraph.MainGraph) { inclusive = true }
                }
            },
            onPokemonClick = { pokemonName ->
                navController.navigate(HomeRoutes.DetailPokemon(pokemonName))
            }
        )
    }
}