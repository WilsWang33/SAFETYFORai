package com.wsp.safetyai.data

import com.wsp.safetyai.data.local.ThreatEntity
import com.wsp.safetyai.threat.model.ThreatReport
import com.wsp.safetyai.threat.model.ThreatSource
import com.wsp.safetyai.threat.model.ThreatStatus

fun ThreatEntity.toThreatReport(): ThreatReport {
    return ThreatReport(
        source = ThreatSource.fromStorage(source),
        severity = severity,
        confidence = confidence,
        affectedUsers = affectedUsers,
        containmentReady = containmentReady,
        description = description
    )
}

fun ThreatReport.toNewEntity(
    status: ThreatStatus = ThreatStatus.OPEN,
    createdAt: Long = System.currentTimeMillis()
): ThreatEntity {
    return ThreatEntity(
        id = 0,
        source = source.name,
        severity = severity,
        confidence = confidence,
        affectedUsers = affectedUsers,
        containmentReady = containmentReady,
        description = description,
        status = status.name,
        createdAt = createdAt
    )
}
