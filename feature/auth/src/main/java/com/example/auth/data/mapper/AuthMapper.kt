package com.example.auth.data.mapper

import com.example.auth.domain.model.UserDomainModel
import com.example.database.entitiy.UserEntity

internal fun UserEntity.toDomain(): UserDomainModel {
    return UserDomainModel(
        id = id,
        username = username,
        email = email,
        createdAt = createdAt
    )
}