package com.wsp.safetyai.threat.model

enum class ThreatStatus {
    OPEN,
    TRIAGED,
    MITIGATED,
    CLOSED;

    companion object {
        fun fromStorage(value: String): ThreatStatus =
            runCatching { valueOf(value) }.getOrElse { OPEN }
    }
}
