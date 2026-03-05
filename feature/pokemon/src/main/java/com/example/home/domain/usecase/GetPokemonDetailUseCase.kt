package com.example.home.domain.usecase

import com.example.home.domain.model.PokemonDetailDomainModel
import com.example.home.domain.repository.PokemonRepository
import javax.inject.Inject

class GetPokemonDetailUseCase @Inject constructor(
    private val pokemonRepository: PokemonRepository
) {
    suspend operator fun invoke(name: String): Result<PokemonDetailDomainModel> {
        return pokemonRepository.getPokemonDetail(name)
    }
}
