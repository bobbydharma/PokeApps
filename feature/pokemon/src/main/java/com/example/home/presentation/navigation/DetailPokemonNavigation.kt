package com.example.home.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.common.navigation.HomeRoutes
import com.example.home.presentation.detail.DetailScreen

fun NavGraphBuilder.detailPokemonScreen(
    navController: NavController
) {
    composable<HomeRoutes.DetailPokemon> {
        DetailScreen(
            onNavigateBack = {
                navController.popBackStack()
            }
        )
    }
}