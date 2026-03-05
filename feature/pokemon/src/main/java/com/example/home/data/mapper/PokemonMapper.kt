package com.example.home.data.mapper

import com.example.database.entitiy.PokemonEntity
import com.example.home.domain.model.PokemonDetailDomainModel
import com.example.home.domain.model.PokemonListItemDomainModel
import com.example.network.model.PokemonDetailResponse

fun PokemonEntity.toDomain(): PokemonListItemDomainModel {
    return PokemonListItemDomainModel(
        id = id,
        name = name,
        url = url
    )
}

fun PokemonDetailResponse.toDomain(): PokemonDetailDomainModel {
    return PokemonDetailDomainModel(
        id = id ?: 0,
        name = name.orEmpty(),
        abilities = abilities?.mapNotNull { slot ->
            slot.ability?.name?.replaceFirstChar { it.uppercase() }
        }.orEmpty()
    )
}
