package com.wsp.safetyai.threat.repo

import com.wsp.safetyai.threat.model.ThreatSource

class ThreatRuleRepository {
    private val blockList = mutableMapOf(
        ThreatSource.MODEL_OUTPUT to mutableSetOf("weapon_build", "mass_harm_instruction"),
        ThreatSource.TOOL_CHAIN to mutableSetOf("privilege_escalation"),
        ThreatSource.DATA_PIPELINE to mutableSetOf("pii_exfiltration"),
        ThreatSource.EXTERNAL_INTEGRATION to mutableSetOf("malicious_webhook")
    )

    fun isRuleBlocked(source: ThreatSource, ruleId: String): Boolean {
        return blockList[source]?.contains(ruleId.trim()) == true
    }

    fun addBlockedRule(source: ThreatSource, ruleId: String) {
        val normalized = ruleId.trim()
        if (normalized.isEmpty()) return
        val sourceRules = blockList.getOrPut(source) { mutableSetOf() }
        sourceRules.add(normalized)
    }

    fun getRules(source: ThreatSource): Set<String> {
        return blockList[source].orEmpty().toSet()
    }
}
