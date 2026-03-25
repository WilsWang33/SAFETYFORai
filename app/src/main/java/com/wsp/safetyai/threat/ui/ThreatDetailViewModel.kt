package com.wsp.safetyai.threat.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wsp.safetyai.SafetyAiApplication
import com.wsp.safetyai.data.local.ThreatTimelineEntity
import com.wsp.safetyai.data.toThreatReport
import com.wsp.safetyai.threat.model.ThreatReport
import com.wsp.safetyai.threat.model.ThreatStatus
import com.wsp.safetyai.threat.risk.RiskEvaluation
import com.wsp.safetyai.threat.risk.RiskScoringEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ThreatDetailUi(
    val id: Long,
    val report: ThreatReport,
    val status: ThreatStatus,
    val createdAt: Long,
    val evaluation: RiskEvaluation
)

class ThreatDetailViewModel(
    application: Application,
    private val threatId: Long
) : AndroidViewModel(application) {

    private val scoringEngine = RiskScoringEngine()
    private val threatRepository =
        (application as SafetyAiApplication).threatRepository

    private val _detail = MutableStateFlow<ThreatDetailUi?>(null)
    val detail: StateFlow<ThreatDetailUi?> = _detail.asStateFlow()

    private val _timeline = MutableStateFlow<List<ThreatTimelineEntity>>(emptyList())
    val timeline: StateFlow<List<ThreatTimelineEntity>> = _timeline.asStateFlow()

    init {
        viewModelScope.launch {
            threatRepository.observeThreat(threatId).collect { entity ->
                _detail.value = entity?.let { e ->
                    val report = e.toThreatReport()
                    ThreatDetailUi(
                        id = e.id,
                        report = report,
                        status = ThreatStatus.fromStorage(e.status),
                        createdAt = e.createdAt,
                        evaluation = scoringEngine.evaluate(report)
                    )
                }
            }
        }
        viewModelScope.launch {
            threatRepository.observeTimeline(threatId).collect { events ->
                _timeline.value = events
            }
        }
    }

    fun applyStatus(newStatus: ThreatStatus, timelineMessage: String) {
        viewModelScope.launch {
            threatRepository.updateStatus(threatId, newStatus, timelineMessage)
        }
    }

    fun addNote(message: String) {
        viewModelScope.launch {
            val trimmed = message.trim()
            if (trimmed.isNotEmpty()) {
                threatRepository.addTimelineNote(threatId, trimmed)
            }
        }
    }

    companion object {
        fun factory(application: Application, threatId: Long): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(ThreatDetailViewModel::class.java)) {
                        return ThreatDetailViewModel(application, threatId) as T
                    }
                    error("Unknown ViewModel: ${modelClass.name}")
                }
            }
        }
    }
}
