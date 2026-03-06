package com.example.pokeapps.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.example.auth.navigation.authGraph
import com.example.home.navigation.detailPokemonScreen

@Composable
fun AppNavGraph(
    startDestination: Any
) {
    val rootNavController = rememberNavController()

    NavHost(
        navController = rootNavController,
        startDestination = startDestination
    ) {
        authGraph(navController = rootNavController)
        mainScreen(navController = rootNavController)
        detailPokemonScreen(navController = rootNavController)
    }
}