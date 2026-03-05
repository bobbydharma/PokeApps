package com.example.database.di

import android.content.Context
import androidx.room.Room
import com.example.database.PokeAppsDatabase
import com.example.database.dao.PokemonDao
import com.example.database.dao.RemoteKeyDao
import com.example.database.dao.SessionDao
import com.example.database.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PokeAppsDatabase {
        return Room.databaseBuilder(
            context,
            PokeAppsDatabase::class.java,
            "pokeapps_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideUserDao(database: PokeAppsDatabase): UserDao = database.userDao()

    @Provides
    fun provideSessionDao(database: PokeAppsDatabase): SessionDao = database.sessionDao()

    @Provides
    fun providePokemonDao(database: PokeAppsDatabase): PokemonDao = database.pokemonDao()

    @Provides
    fun provideRemoteKeyDao(database: PokeAppsDatabase): RemoteKeyDao = database.remoteKeyDao()

}