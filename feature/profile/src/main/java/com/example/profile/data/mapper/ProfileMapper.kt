package com.example.profile.data.mapper

import com.example.database.entitiy.UserEntity
import com.example.profile.domain.model.UserProfileDomainModel

internal fun UserEntity.toDomain(): UserProfileDomainModel {
    return UserProfileDomainModel(
        id = id,
        username = username,
        email = email,
        createdAt = createdAt
    )
}