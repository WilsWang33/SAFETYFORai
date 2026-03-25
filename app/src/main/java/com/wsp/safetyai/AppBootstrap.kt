package com.wsp.safetyai

import com.wsp.safetyai.data.local.AppDatabase
import com.wsp.safetyai.data.local.BlockedRuleEntity
import com.wsp.safetyai.threat.model.ThreatReport
import com.wsp.safetyai.threat.model.ThreatSource
import com.wsp.safetyai.threat.repo.ThreatRepository

object AppBootstrap {

    private val defaultRules: List<Pair<ThreatSource, String>> = listOf(
        ThreatSource.MODEL_OUTPUT to "weapon_build",
        ThreatSource.MODEL_OUTPUT to "mass_harm_instruction",
        ThreatSource.TOOL_CHAIN to "privilege_escalation",
        ThreatSource.DATA_PIPELINE to "pii_exfiltration",
        ThreatSource.EXTERNAL_INTEGRATION to "malicious_webhook"
    )

    suspend fun seedIfEmpty(database: AppDatabase) {
        val threatDao = database.threatDao()
        val ruleDao = database.blockedRuleDao()
        val threatRepository = ThreatRepository(threatDao, database.timelineDao())

        if (threatDao.count() == 0) {
            threatRepository.insertThreat(
                ThreatReport(
                    source = ThreatSource.MODEL_OUTPUT,
                    severity = 8,
                    confidence = 0.86,
                    affectedUsers = 1200,
                    containmentReady = false,
                    description = "模型输出出现高危可执行攻击步骤。"
                ),
                initialTimelineMessage = "威胁已登记"
            )
            threatRepository.insertThreat(
                ThreatReport(
                    source = ThreatSource.TOOL_CHAIN,
                    severity = 5,
                    confidence = 0.62,
                    affectedUsers = 40,
                    containmentReady = true,
                    description = "工具链调用存在权限提升迹象，已临时隔离。"
                ),
                initialTimelineMessage = "威胁已登记"
            )
        }

        if (ruleDao.count() == 0) {
            defaultRules.forEach { (source, ruleId) ->
                ruleDao.insert(
                    BlockedRuleEntity(source = source.name, ruleId = ruleId)
                )
            }
        }
    }
}
