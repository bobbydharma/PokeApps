package com.example.profile.domain.model

data class UserProfileDomainModel (
    val id: Long,
    val username: String,
    val email: String,
    val createdAt: Long
)