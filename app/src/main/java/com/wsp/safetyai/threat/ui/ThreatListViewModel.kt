package com.wsp.safetyai.threat.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wsp.safetyai.SafetyAiApplication
import com.wsp.safetyai.data.toThreatReport
import com.wsp.safetyai.threat.model.ThreatReport
import com.wsp.safetyai.threat.model.ThreatSource
import com.wsp.safetyai.threat.model.ThreatStatus
import com.wsp.safetyai.threat.risk.RiskLevel
import com.wsp.safetyai.threat.risk.RiskScoringEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ThreatListRow(
    val id: Long,
    val source: ThreatSource,
    val descriptionPreview: String,
    val riskLevel: RiskLevel,
    val score: Int,
    val status: ThreatStatus
)

class ThreatListViewModel(application: Application) : AndroidViewModel(application) {

    private val scoringEngine = RiskScoringEngine()
    private val threatRepository =
        (application as SafetyAiApplication).threatRepository

    private val _items = MutableStateFlow<List<ThreatListRow>>(emptyList())
    val items: StateFlow<List<ThreatListRow>> = _items.asStateFlow()

    init {
        viewModelScope.launch {
            threatRepository.observeAllThreats().collect { entities ->
                _items.value = entities.map { entity ->
                    val report = entity.toThreatReport()
                    val evaluation = scoringEngine.evaluate(report)
                    ThreatListRow(
                        id = entity.id,
                        source = report.source,
                        descriptionPreview = report.description.toPreview(80),
                        riskLevel = evaluation.level,
                        score = evaluation.score,
                        status = ThreatStatus.fromStorage(entity.status)
                    )
                }
            }
        }
    }

    fun addSampleThreat() {
        viewModelScope.launch {
            val report = ThreatReport(
                source = ThreatSource.MODEL_OUTPUT,
                severity = (4..9).random(),
                confidence = (50..95).random() / 100.0,
                affectedUsers = listOf(0, 5, 80, 500, 5000).random(),
                containmentReady = kotlin.random.Random.nextBoolean(),
                description = "手动添加的样例威胁，用于演练评分与处置流程。"
            )
            threatRepository.insertThreat(report, initialTimelineMessage = "威胁已登记")
        }
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(ThreatListViewModel::class.java)) {
                        return ThreatListViewModel(application) as T
                    }
                    error("Unknown ViewModel: ${modelClass.name}")
                }
            }
        }
    }
}

private fun String.toPreview(max: Int): String {
    if (length <= max) return this
    return take(max) + "…"
}
