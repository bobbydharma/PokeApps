package com.example.common.navigation

import kotlinx.serialization.Serializable

object AuthRoutes {
    @Serializable
    data object Login

    @Serializable
    data object Register
}