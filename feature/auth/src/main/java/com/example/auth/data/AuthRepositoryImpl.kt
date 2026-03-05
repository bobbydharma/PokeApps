package com.example.auth.data

import com.example.auth.domain.model.UserDomainModel
import com.example.auth.domain.repository.AuthRepository
import com.example.database.dao.SessionDao
import com.example.database.dao.UserDao
import com.example.database.entitiy.SessionEntity
import com.example.database.entitiy.UserEntity
import java.security.MessageDigest
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val sessionDao: SessionDao
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<UserDomainModel> {
        return try {
            val hashedPassword = hashPassword(password)
            val userEntity = userDao.getUserByUsernameAndPassword(username, hashedPassword)
                ?: return Result.failure(IllegalArgumentException("Invalid username or password"))

            sessionDao.insert(SessionEntity(userId = userEntity.id))
            Result.success(userEntity.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun UserEntity.toDomain(): UserDomainModel {
        return UserDomainModel(
            id = id,
            username = username,
            email = email,
            createdAt = createdAt
        )
    }
}
