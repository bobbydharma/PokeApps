package com.example.profile.domain.repository

import com.example.profile.domain.model.UserProfileDomainModel

interface ProfileRepository {
    suspend fun getCurrentUser(): UserProfileDomainModel?
    suspend fun logout(): Result<Unit>
}