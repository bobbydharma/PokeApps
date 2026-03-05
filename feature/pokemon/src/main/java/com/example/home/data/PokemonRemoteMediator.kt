package com.example.home.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.example.database.PokeAppsDatabase
import com.example.database.entitiy.PokemonEntity
import com.example.database.entitiy.RemoteKeyEntity
import com.example.network.PokeApiService
import retrofit2.HttpException
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@OptIn(ExperimentalPagingApi::class)
class PokemonRemoteMediator @Inject constructor(
    private val database: PokeAppsDatabase,
    private val apiService: PokeApiService
) : RemoteMediator<Int, PokemonEntity>() {

    private val pokemonDao = database.pokemonDao()
    private val remoteKeyDao = database.remoteKeyDao()

    override suspend fun initialize(): InitializeAction {
        val cacheTimeout = TimeUnit.MILLISECONDS.convert(1, TimeUnit.HOURS)
        val creationTime = remoteKeyDao.getCreationTime() ?: 0L

        return if (System.currentTimeMillis() - creationTime < cacheTimeout) {
            InitializeAction.SKIP_INITIAL_REFRESH
        } else {
            InitializeAction.LAUNCH_INITIAL_REFRESH
        }
    }

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, PokemonEntity>
    ): MediatorResult {

        val page = when (loadType) {
            LoadType.REFRESH -> {
                val remoteKeys = getRemoteKeyClosestToCurrentPosition(state)
                remoteKeys?.nextKey?.minus(1) ?: 0
            }
            LoadType.PREPEND -> {
                val remoteKeys = getRemoteKeyForFirstItem(state)
                val prevKey = remoteKeys?.prevKey
                    ?: return MediatorResult.Success(endOfPaginationReached = remoteKeys != null)
                prevKey
            }
            LoadType.APPEND -> {
                val remoteKeys = getRemoteKeyForLastItem(state)
                val nextKey = remoteKeys?.nextKey
                    ?: return MediatorResult.Success(endOfPaginationReached = remoteKeys != null)
                nextKey
            }
        }

        try {
            val limit = state.config.pageSize
            val offset = page * limit
            val response = apiService.getPokemonList(limit = limit, offset = offset)
            val pokemons = response.results ?: emptyList()
            val endOfPaginationReached = response.next == null

            database.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    remoteKeyDao.clearAllRemoteKeys()
                    pokemonDao.clearAll()
                }

                val prevKey = if (page == 0) null else page - 1
                val nextKey = if (endOfPaginationReached) null else page + 1

                val keys = pokemons.map { item ->
                    val pokemonId = extractIdFromUrl(item.url.orEmpty())
                    RemoteKeyEntity(id = pokemonId, prevKey = prevKey, nextKey = nextKey)
                }

                val pokemonEntities = pokemons.mapIndexed { index, item ->
                    val pokemonId = extractIdFromUrl(item.url.orEmpty())
                    PokemonEntity(
                        id = pokemonId,
                        name = item.name.orEmpty(),
                        url = item.url.orEmpty(),
                        orderIndex = offset + index
                    )
                }

                // Insert ke Room secara bersamaan
                remoteKeyDao.insertAll(keys)
                pokemonDao.insertAll(pokemonEntities)
            }

            return MediatorResult.Success(endOfPaginationReached = endOfPaginationReached)
        } catch (e: IOException) {
            return MediatorResult.Error(e)
        } catch (e: HttpException) {
            return MediatorResult.Error(e)
        }
    }

    private suspend fun getRemoteKeyClosestToCurrentPosition(
        state: PagingState<Int, PokemonEntity>
    ): RemoteKeyEntity? {
        return state.anchorPosition?.let { position ->
            state.closestItemToPosition(position)?.id?.let { pokemonId ->
                remoteKeyDao.getRemoteKeyById(pokemonId)
            }
        }
    }

    private suspend fun getRemoteKeyForFirstItem(
        state: PagingState<Int, PokemonEntity>
    ): RemoteKeyEntity? {
        return state.pages.firstOrNull { it.data.isNotEmpty() }?.data?.firstOrNull()
            ?.let { pokemon -> remoteKeyDao.getRemoteKeyById(pokemon.id) }
    }

    private suspend fun getRemoteKeyForLastItem(
        state: PagingState<Int, PokemonEntity>
    ): RemoteKeyEntity? {
        return state.pages.lastOrNull { it.data.isNotEmpty() }?.data?.lastOrNull()
            ?.let { pokemon -> remoteKeyDao.getRemoteKeyById(pokemon.id) }
    }

    private fun extractIdFromUrl(url: String): Int {
        return url.trimEnd('/').substringAfterLast('/').toIntOrNull() ?: 0
    }
}
