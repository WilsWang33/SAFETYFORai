package com.wsp.safetyai.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "threats")
data class ThreatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val source: String,
    val severity: Int,
    val confidence: Double,
    val affectedUsers: Int,
    val containmentReady: Boolean,
    val description: String,
    val status: String,
    val createdAt: Long
)
