package com.example.auth.domain.repository

import com.example.auth.domain.model.UserDomainModel

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<UserDomainModel>
    suspend fun register(username: String, email: String, password: String): Result<UserDomainModel>
    suspend fun hasActiveSession(): Boolean
}