package com.example.home.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.example.database.PokeAppsDatabase
import com.example.home.data.mapper.toDomain
import com.example.home.domain.model.PokemonDetailDomainModel
import com.example.home.domain.model.PokemonListItemDomainModel
import com.example.home.domain.repository.PokemonRepository
import com.example.network.PokeApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PokemonRepositoryImpl @Inject constructor(
    private val database: PokeAppsDatabase,
    private val apiService: PokeApiService
) : PokemonRepository {

    private val pokemonDao = database.pokemonDao()

    @OptIn(ExperimentalPagingApi::class)
    override fun getPokemonPagingData(): Flow<PagingData<PokemonListItemDomainModel>> {
        return Pager(
            config = PagingConfig(
                pageSize = PAGE_SIZE,
                prefetchDistance = 2,
                enablePlaceholders = true
            ),
            remoteMediator = PokemonRemoteMediator(database, apiService),
            pagingSourceFactory = { pokemonDao.pagingSource() }
        ).flow.map { pagingData ->
            pagingData.map { entity -> entity.toDomain() }
        }
    }

    override suspend fun searchPokemon(query: String): List<PokemonListItemDomainModel> {
        return pokemonDao.searchByName(query).map { it.toDomain() }
    }

    override suspend fun getPokemonDetail(name: String): Result<PokemonDetailDomainModel> {
        return try {
            val response = apiService.getPokemonDetail(name)
            val detail = response.toDomain()
            Result.success(detail)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        const val PAGE_SIZE = 10
    }
}
