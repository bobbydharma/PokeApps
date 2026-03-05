package com.example.auth.data

import com.example.auth.data.mapper.toDomain
import com.example.auth.domain.model.UserDomainModel
import com.example.auth.domain.repository.AuthRepository
import com.example.common.coroutines.DispatcherProvider
import com.example.common.utils.HashUtil
import com.example.database.dao.SessionDao
import com.example.database.dao.UserDao
import com.example.database.entitiy.SessionEntity
import com.example.database.entitiy.UserEntity
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val sessionDao: SessionDao,
    private val dispatchers: DispatcherProvider
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<UserDomainModel> {
        return withContext(dispatchers.io) {
            try {
                val hashedPassword = HashUtil.hashString(password)
                val userEntity = userDao.getUserByUsernameAndPassword(username, hashedPassword)
                    ?: return@withContext Result.failure(IllegalArgumentException("Invalid username or password"))

                sessionDao.insert(SessionEntity(userId = userEntity.id))
                Result.success(userEntity.toDomain())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun register(username: String, email: String, password: String): Result<UserDomainModel> {
        return withContext(dispatchers.io) {
            try {
                if (userDao.isUsernameTaken(username)) {
                    return@withContext Result.failure(IllegalArgumentException("Username is already taken"))
                }

                val hashedPassword = HashUtil.hashString(password)
                val userEntity = UserEntity(
                    username = username,
                    email = email,
                    password = hashedPassword
                )
                val userId = userDao.insert(userEntity)
                val savedUser = userDao.getUserById(userId)
                    ?: return@withContext Result.failure(Exception("Failed to create user"))

                sessionDao.insert(SessionEntity(userId = savedUser.id))
                Result.success(savedUser.toDomain())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun hasActiveSession(): Boolean {
        return withContext(dispatchers.io) {
            sessionDao.getSession() != null
        }
    }
}
