package com.wsp.safetyai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ThreatTimelineDao {
    @Query(
        "SELECT * FROM threat_timeline WHERE threatId = :threatId ORDER BY createdAt ASC"
    )
    fun observeForThreat(threatId: Long): Flow<List<ThreatTimelineEntity>>

    @Insert
    suspend fun insert(entity: ThreatTimelineEntity)
}
