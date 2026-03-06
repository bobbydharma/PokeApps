package com.example.profile.data

import com.example.database.dao.SessionDao
import com.example.database.dao.UserDao
import com.example.profile.domain.model.UserProfileDomainModel
import com.example.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val sessionDao: SessionDao
) : ProfileRepository {

    override suspend fun getCurrentUser(): UserProfileDomainModel? {
        val session = sessionDao.getSession() ?: return null
        val user = userDao.getUserById(session.userId) ?: return null
        return UserProfileDomainModel(
            id = user.id,
            username = user.username,
            email = user.email,
            createdAt = user.createdAt
        )
    }

    override suspend fun logout() {
        sessionDao.clearSession()
    }
}