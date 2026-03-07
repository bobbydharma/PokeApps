package com.example.profile.data

import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.common.coroutines.DispatcherProvider
import com.example.database.dao.UserDao
import com.example.profile.data.mapper.toDomain
import com.example.profile.domain.model.UserProfileDomainModel
import com.example.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val sharedPreferences: SharedPreferences,
    private val dispatchers: DispatcherProvider
) : ProfileRepository {

    companion object {
        private const val KEY_LOGGED_IN_USER_ID = "logged_in_user_id"
    }

    override suspend fun getCurrentUser(): UserProfileDomainModel? {
        val userId = withContext(dispatchers.io) {
            sharedPreferences.getLong(KEY_LOGGED_IN_USER_ID, -1L)
        }
        if (userId == -1L) {
            return null
        }

        val user = userDao.getUserById(userId) ?: return null

        return user.toDomain()
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            withContext(dispatchers.io) {
                sharedPreferences.edit { remove(KEY_LOGGED_IN_USER_ID) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}