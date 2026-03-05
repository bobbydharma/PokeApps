package com.example.auth.domain.usecase

import com.example.auth.domain.model.UserDomainModel
import com.example.auth.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    companion object {
        const val MIN_USERNAME_LENGTH = 3
        const val MIN_PASSWORD_LENGTH = 6
        private val EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$".toRegex()
    }

    suspend operator fun invoke(
        username: String, email: String, password: String, confirmPassword: String
    ): Result<UserDomainModel> {
        val trimmedUsername = username.trim()
        val trimmedEmail = email.trim()

        if (trimmedUsername.isBlank()) {
            return Result.failure(IllegalArgumentException("Username cannot be empty"))
        }
        if (trimmedUsername.length < MIN_USERNAME_LENGTH) {
            return Result.failure(IllegalArgumentException("Username must be at least $MIN_USERNAME_LENGTH characters"))
        }
        if (trimmedEmail.isBlank()) {
            return Result.failure(IllegalArgumentException("Email cannot be empty"))
        }
        if (!EMAIL_REGEX.matches(trimmedEmail)) {
            return Result.failure(IllegalArgumentException("Invalid email format"))
        }
        if (password.isBlank()) {
            return Result.failure(IllegalArgumentException("Password cannot be empty"))
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            return Result.failure(IllegalArgumentException("Password must be at least $MIN_PASSWORD_LENGTH characters"))
        }
        if (password != confirmPassword) {
            return Result.failure(IllegalArgumentException("Passwords do not match"))
        }

        return authRepository.register(trimmedUsername, trimmedEmail, password)
    }
}
