package com.example.home.data.mapper

import com.example.database.entitiy.PokemonEntity
import com.example.home.domain.model.PokemonDetailDomainModel
import com.example.home.domain.model.PokemonListItemDomainModel
import com.example.network.model.PokemonDetailResponse

private const val SPRITE_BASE_URL =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon"
private const val OFFICIAL_ARTWORK_BASE_URL =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork"

internal fun PokemonEntity.toDomain(): PokemonListItemDomainModel {
    return PokemonListItemDomainModel(
        id = id,
        name = name,
        url = "$SPRITE_BASE_URL/$id.png"
    )
}

internal fun PokemonDetailResponse.toDomain(): PokemonDetailDomainModel {
    return PokemonDetailDomainModel(
        id = id ?: 0,
        name = name.orEmpty(),
        abilities = abilities?.mapNotNull { slot ->
            slot.ability?.name?.replaceFirstChar { it.uppercase() }
        }.orEmpty(),
        url = "$OFFICIAL_ARTWORK_BASE_URL/$id.png"
    )
}

internal fun PokemonDetailResponse.toEntity(): PokemonEntity {
    val pokemonId = this.id ?: 0
    return PokemonEntity(
        id = pokemonId,
        name = name.orEmpty(),
        url = "$OFFICIAL_ARTWORK_BASE_URL/$id.png",
        orderIndex = pokemonId
    )
}
