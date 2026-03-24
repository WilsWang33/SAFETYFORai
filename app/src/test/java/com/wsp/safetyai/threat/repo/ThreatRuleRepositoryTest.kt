package com.wsp.safetyai.threat.repo

import com.wsp.safetyai.threat.model.ThreatSource
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThreatRuleRepositoryTest {

    @Test
    fun `add blocked rule should be queryable`() {
        val repository = ThreatRuleRepository()
        val ruleId = "unsafe_auto_exec"

        repository.addBlockedRule(ThreatSource.TOOL_CHAIN, ruleId)

        assertTrue(repository.isRuleBlocked(ThreatSource.TOOL_CHAIN, ruleId))
    }

    @Test
    fun `empty rule should be ignored`() {
        val repository = ThreatRuleRepository()
        repository.addBlockedRule(ThreatSource.DATA_PIPELINE, " ")

        assertFalse(repository.isRuleBlocked(ThreatSource.DATA_PIPELINE, ""))
    }
}
