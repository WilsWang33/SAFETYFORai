package com.wsp.safetyai.threat.repo

import com.wsp.safetyai.data.local.BlockedRuleDao
import com.wsp.safetyai.data.local.BlockedRuleEntity
import com.wsp.safetyai.threat.model.ThreatSource
import kotlinx.coroutines.flow.Flow

class ThreatRuleRepository(
    private val blockedRuleDao: BlockedRuleDao
) {

    suspend fun isRuleBlocked(source: ThreatSource, ruleId: String): Boolean {
        val normalized = ruleId.trim()
        if (normalized.isEmpty()) return false
        return blockedRuleDao.countRule(source.name, normalized) > 0
    }

    suspend fun addBlockedRule(source: ThreatSource, ruleId: String) {
        val normalized = ruleId.trim()
        if (normalized.isEmpty()) return
        blockedRuleDao.insert(
            BlockedRuleEntity(source = source.name, ruleId = normalized)
        )
    }

    suspend fun removeBlockedRule(source: ThreatSource, ruleId: String) {
        blockedRuleDao.deleteBySourceAndRule(source.name, ruleId.trim())
    }

    fun observeRuleIds(source: ThreatSource): Flow<List<String>> {
        return blockedRuleDao.observeRuleIds(source.name)
    }
}
