package com.wsp.safetyai.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedRuleDao {
    @Query("SELECT ruleId FROM blocked_rules WHERE source = :source ORDER BY ruleId ASC")
    fun observeRuleIds(source: String): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM blocked_rules WHERE source = :source AND ruleId = :ruleId")
    suspend fun countRule(source: String, ruleId: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: BlockedRuleEntity): Long

    @Query("DELETE FROM blocked_rules WHERE source = :source AND ruleId = :ruleId")
    suspend fun deleteBySourceAndRule(source: String, ruleId: String)

    @Query("SELECT COUNT(*) FROM blocked_rules")
    suspend fun count(): Int
}
