package com.example.common.navigation

import kotlinx.serialization.Serializable

object RootGraph {
    @Serializable
    data object AuthGraph
    @Serializable
    data object MainGraph
}