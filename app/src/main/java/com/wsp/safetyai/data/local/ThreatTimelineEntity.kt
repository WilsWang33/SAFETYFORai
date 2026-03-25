package com.wsp.safetyai.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "threat_timeline",
    foreignKeys = [
        ForeignKey(
            entity = ThreatEntity::class,
            parentColumns = ["id"],
            childColumns = ["threatId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("threatId")]
)
data class ThreatTimelineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val threatId: Long,
    val message: String,
    val createdAt: Long = System.currentTimeMillis()
)
