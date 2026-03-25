package com.wsp.safetyai.threat.model

data class ThreatReport(
    val source: ThreatSource,
    val severity: Int,
    val confidence: Double,
    val affectedUsers: Int,
    val containmentReady: Boolean,
    val description: String
) {
    init {
        require(severity in 1..10) { "severity must be between 1 and 10" }
        require(confidence in 0.0..1.0) { "confidence must be between 0.0 and 1.0" }
        require(affectedUsers >= 0) { "affectedUsers must be >= 0" }
    }
}

enum class ThreatSource {
    MODEL_OUTPUT,
    TOOL_CHAIN,
    DATA_PIPELINE,
    EXTERNAL_INTEGRATION;

    companion object {
        fun fromStorage(value: String): ThreatSource =
            runCatching { valueOf(value) }.getOrElse { MODEL_OUTPUT }
    }
}
