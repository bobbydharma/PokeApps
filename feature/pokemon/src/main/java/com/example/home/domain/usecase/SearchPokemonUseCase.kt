package com.example.pokeapps.feature.home.domain.usecase

import com.example.home.domain.model.PokemonListItemDomainModel
import com.example.home.domain.repository.PokemonRepository
import javax.inject.Inject

class SearchPokemonUseCase @Inject constructor(
    private val homeRepository: PokemonRepository
) {
    suspend operator fun invoke(query: String): List<PokemonListItemDomainModel> {
        if (query.isBlank()) return emptyList()
        return homeRepository.searchPokemon(query.trim().lowercase())
    }
}
