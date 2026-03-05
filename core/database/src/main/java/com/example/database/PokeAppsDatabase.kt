package com.example.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.database.dao.PokemonDao
import com.example.database.dao.RemoteKeyDao
import com.example.database.dao.SessionDao
import com.example.database.dao.UserDao
import com.example.database.entitiy.PokemonEntity
import com.example.database.entitiy.RemoteKeyEntity
import com.example.database.entitiy.SessionEntity
import com.example.database.entitiy.UserEntity

@Database(
    entities = [
        UserEntity::class,
        SessionEntity::class,
        PokemonEntity::class,
        RemoteKeyEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PokeAppsDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun sessionDao(): SessionDao
    abstract fun pokemonDao(): PokemonDao
    abstract fun remoteKeyDao(): RemoteKeyDao
}