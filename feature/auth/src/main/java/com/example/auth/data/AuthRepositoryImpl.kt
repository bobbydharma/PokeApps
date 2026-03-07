package com.example.auth.data

import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.auth.data.mapper.toDomain
import com.example.auth.domain.model.UserDomainModel
import com.example.auth.domain.repository.AuthRepository
import com.example.common.coroutines.DispatcherProvider
import com.example.common.utils.HashUtil
import com.example.database.dao.UserDao
import com.example.database.entitiy.UserEntity
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val sharedPreferences: SharedPreferences,
    private val dispatchers: DispatcherProvider
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<UserDomainModel> {
        return try {
            val hashedPassword = withContext(dispatchers.default) {
                HashUtil.hashString(password)
            }

            val userEntity = userDao.getUserByUsernameAndPassword(username, hashedPassword)
                ?: return Result.failure(IllegalArgumentException("Invalid username or password"))

            withContext(dispatchers.io) {
                sharedPreferences.edit {
                    putLong(KEY_LOGGED_IN_USER_ID, userEntity.id)
                }
            }

            Result.success(userEntity.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(
        username: String, email: String, password: String
    ): Result<UserDomainModel> {
        return try {
            if (userDao.isUsernameTaken(username)) {
                return Result.failure(IllegalArgumentException("Username is already taken"))
            }

            val hashedPassword = withContext(dispatchers.default) {
                HashUtil.hashString(password)
            }

            val userEntity = UserEntity(
                username = username, email = email, password = hashedPassword
            )
            val userId = userDao.insert(userEntity)
            val savedUser = userDao.getUserById(userId)
                ?: return Result.failure(Exception("Failed to create user"))

            Result.success(savedUser.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun hasActiveSession(): Boolean {
        return try {
            withContext(dispatchers.io) {
                sharedPreferences.contains(KEY_LOGGED_IN_USER_ID)
            }
        } catch (_: Exception) {
            false
        }
    }

    companion object {
        private const val KEY_LOGGED_IN_USER_ID = "logged_in_user_id"
    }
}
