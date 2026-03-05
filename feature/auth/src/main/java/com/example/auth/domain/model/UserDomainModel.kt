package com.example.auth.domain.model

data class UserDomainModel (
    val id: Long,
    val username: String,
    val email: String,
    val createdAt: Long
)