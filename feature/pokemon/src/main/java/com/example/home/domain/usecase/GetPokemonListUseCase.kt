package com.example.pokeapps.feature.home.domain.usecase

import androidx.paging.PagingData
import com.example.home.domain.model.PokemonListItemDomainModel
import com.example.home.domain.repository.PokemonRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPokemonListUseCase @Inject constructor(
    private val homeRepository: PokemonRepository
) {
    operator fun invoke(): Flow<PagingData<PokemonListItemDomainModel>> {
        return homeRepository.getPokemonPagingData()
    }
}
