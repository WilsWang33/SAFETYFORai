package com.wsp.safetyai

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.wsp.safetyai.threat.model.ThreatReport
import com.wsp.safetyai.threat.model.ThreatSource
import com.wsp.safetyai.threat.risk.RiskScoringEngine

class MainActivity : AppCompatActivity() {
    private val riskScoringEngine = RiskScoringEngine()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val sampleReport = ThreatReport(
            source = ThreatSource.MODEL_OUTPUT,
            severity = 8,
            confidence = 0.86,
            affectedUsers = 1200,
            containmentReady = false,
            description = "模型输出出现高危可执行攻击步骤。"
        )
        val evaluation = riskScoringEngine.evaluate(sampleReport)

        findViewById<TextView>(R.id.riskLevelText).text = getString(
            R.string.risk_level,
            evaluation.level.name,
            evaluation.score
        )
        findViewById<TextView>(R.id.riskReasonText).text = getString(
            R.string.risk_reason,
            evaluation.reason
        )
    }
}
