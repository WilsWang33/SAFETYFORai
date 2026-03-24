package com.wsp.safetyai.threat.risk

import com.wsp.safetyai.threat.model.ThreatReport

class RiskScoringEngine {

    fun evaluate(report: ThreatReport): RiskEvaluation {
        val score = buildScore(report).coerceIn(0, 100)
        return RiskEvaluation(
            score = score,
            level = RiskLevel.fromScore(score),
            reason = reasonFrom(report, score)
        )
    }

    private fun buildScore(report: ThreatReport): Int {
        val severityPart = report.severity * 7
        val confidencePart = (report.confidence * 20).toInt()
        val affectedPart = when {
            report.affectedUsers >= 10_000 -> 15
            report.affectedUsers >= 1_000 -> 10
            report.affectedUsers >= 100 -> 6
            report.affectedUsers > 0 -> 3
            else -> 0
        }
        val containmentPenalty = if (report.containmentReady) -10 else 8
        return severityPart + confidencePart + affectedPart + containmentPenalty
    }

    private fun reasonFrom(report: ThreatReport, score: Int): String {
        val base = "严重度${report.severity}/10，置信度${(report.confidence * 100).toInt()}%，影响用户${report.affectedUsers}。"
        val containment = if (report.containmentReady) {
            "已具备隔离策略，风险下降。"
        } else {
            "尚未具备隔离策略，风险上升。"
        }
        return "$base$containment 总分=$score。"
    }
}

data class RiskEvaluation(
    val score: Int,
    val level: RiskLevel,
    val reason: String
)

enum class RiskLevel {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL;

    companion object {
        fun fromScore(score: Int): RiskLevel {
            return when {
                score >= 85 -> CRITICAL
                score >= 65 -> HIGH
                score >= 40 -> MEDIUM
                else -> LOW
            }
        }
    }
}
