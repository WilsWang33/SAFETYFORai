package com.wsp.safetyai.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "blocked_rules",
    indices = [Index(value = ["source", "ruleId"], unique = true)]
)
data class BlockedRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val source: String,
    val ruleId: String
)
