package com.wsp.safetyai.threat.repo

import com.wsp.safetyai.data.local.ThreatEntity
import com.wsp.safetyai.data.local.ThreatDao
import com.wsp.safetyai.data.local.ThreatTimelineDao
import com.wsp.safetyai.data.local.ThreatTimelineEntity
import com.wsp.safetyai.data.toNewEntity
import com.wsp.safetyai.threat.model.ThreatReport
import com.wsp.safetyai.threat.model.ThreatStatus
import kotlinx.coroutines.flow.Flow

class ThreatRepository(
    private val threatDao: ThreatDao,
    private val timelineDao: ThreatTimelineDao
) {

    fun observeAllThreats(): Flow<List<ThreatEntity>> = threatDao.observeAll()

    fun observeThreat(id: Long): Flow<ThreatEntity?> = threatDao.observeById(id)

    fun observeTimeline(threatId: Long): Flow<List<ThreatTimelineEntity>> =
        timelineDao.observeForThreat(threatId)

    suspend fun insertThreat(report: ThreatReport, initialTimelineMessage: String): Long {
        val id = threatDao.insert(report.toNewEntity())
        timelineDao.insert(
            ThreatTimelineEntity(threatId = id, message = initialTimelineMessage)
        )
        return id
    }

    suspend fun updateStatus(
        threatId: Long,
        newStatus: ThreatStatus,
        timelineMessage: String
    ) {
        val current = threatDao.getById(threatId) ?: return
        if (current.status == newStatus.name) return
        threatDao.update(current.copy(status = newStatus.name))
        timelineDao.insert(
            ThreatTimelineEntity(threatId = threatId, message = timelineMessage)
        )
    }

    suspend fun addTimelineNote(threatId: Long, message: String) {
        timelineDao.insert(
            ThreatTimelineEntity(threatId = threatId, message = message)
        )
    }
}
