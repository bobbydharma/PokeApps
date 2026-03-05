package com.example.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.database.dao.SessionDao
import com.example.database.dao.UserDao
import com.example.database.entitiy.SessionEntity
import com.example.database.entitiy.UserEntity

@Database(
    entities = [
        UserEntity::class,
        SessionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PokeAppsDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun sessionDao(): SessionDao
}