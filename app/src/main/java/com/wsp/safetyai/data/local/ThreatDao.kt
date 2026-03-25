package com.wsp.safetyai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ThreatDao {
    @Query("SELECT * FROM threats ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ThreatEntity>>

    @Query("SELECT * FROM threats WHERE id = :id")
    fun observeById(id: Long): Flow<ThreatEntity?>

    @Query("SELECT * FROM threats WHERE id = :id")
    suspend fun getById(id: Long): ThreatEntity?

    @Insert
    suspend fun insert(entity: ThreatEntity): Long

    @Update
    suspend fun update(entity: ThreatEntity)

    @Query("SELECT COUNT(*) FROM threats")
    suspend fun count(): Int
}
