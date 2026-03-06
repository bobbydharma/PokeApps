package com.example.home.domain.model

data class PokemonDetailDomainModel (
    val id: Int,
    val name: String,
    val abilities: List<String>,
    val url: String
)