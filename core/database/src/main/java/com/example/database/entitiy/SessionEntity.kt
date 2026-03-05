package com.example.database.entitiy

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "session")
data class SessionEntity(
    @PrimaryKey
    val id: Int = 1,
    val userId: Long,
    val loginTime: Long = System.currentTimeMillis()
)