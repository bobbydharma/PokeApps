package com.example.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.database.entitiy.RemoteKeyEntity

@Dao
interface RemoteKeyDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(remoteKeys: List<RemoteKeyEntity>)

    @Query("SELECT * FROM remote_keys WHERE id = :pokemonId")
    suspend fun getRemoteKeyById(pokemonId: Int): RemoteKeyEntity?

    @Query("DELETE FROM remote_keys")
    suspend fun clearAllRemoteKeys()

    @Query("SELECT createdAt FROM remote_keys LIMIT 1")
    suspend fun getCreationTime(): Long?
}