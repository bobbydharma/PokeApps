package com.example.common.navigation

import kotlinx.serialization.Serializable

object HomeRoutes{
    @Serializable
    data object Home
    @Serializable
    data object Profile
    @Serializable
    data class DetailPokemon(
        val name: String
    )
}