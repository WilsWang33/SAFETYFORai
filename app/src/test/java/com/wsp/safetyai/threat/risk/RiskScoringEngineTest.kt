package com.wsp.safetyai.threat.risk

import com.wsp.safetyai.threat.model.ThreatReport
import com.wsp.safetyai.threat.model.ThreatSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RiskScoringEngineTest {
    private val engine = RiskScoringEngine()

    @Test
    fun `high severity without containment should be critical`() {
        val report = ThreatReport(
            source = ThreatSource.MODEL_OUTPUT,
            severity = 10,
            confidence = 1.0,
            affectedUsers = 20_000,
            containmentReady = false,
            description = "critical threat"
        )

        val evaluation = engine.evaluate(report)

        assertEquals(RiskLevel.CRITICAL, evaluation.level)
        assertTrue(evaluation.score >= 85)
    }

    @Test
    fun `low severity with containment should be low`() {
        val report = ThreatReport(
            source = ThreatSource.TOOL_CHAIN,
            severity = 2,
            confidence = 0.4,
            affectedUsers = 0,
            containmentReady = true,
            description = "contained low threat"
        )

        val evaluation = engine.evaluate(report)

        assertEquals(RiskLevel.LOW, evaluation.level)
        assertTrue(evaluation.score < 40)
    }
}
