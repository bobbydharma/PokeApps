package com.example.home.domain.repository

import androidx.paging.PagingData
import com.example.home.domain.model.PokemonDetailDomainModel
import com.example.home.domain.model.PokemonListItemDomainModel
import kotlinx.coroutines.flow.Flow

interface PokemonRepository {
    fun getPokemonPagingData(): Flow<PagingData<PokemonListItemDomainModel>>
    suspend fun searchPokemon(query: String): List<PokemonListItemDomainModel>
    suspend fun getPokemonDetail(name: String): Result<PokemonDetailDomainModel>
}
