package com.wsp.safetyai.threat.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wsp.safetyai.SafetyAiApplication
import com.wsp.safetyai.threat.model.ThreatSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class RulesViewModel(application: Application) : AndroidViewModel(application) {

    private val ruleRepository =
        (application as SafetyAiApplication).ruleRepository

    private val _selectedSource = MutableStateFlow(ThreatSource.MODEL_OUTPUT)
    val selectedSource: StateFlow<ThreatSource> = _selectedSource.asStateFlow()

    private val _rules = MutableStateFlow<List<String>>(emptyList())
    val rules: StateFlow<List<String>> = _rules.asStateFlow()

    init {
        viewModelScope.launch {
            _selectedSource
                .flatMapLatest { source -> ruleRepository.observeRuleIds(source) }
                .collect { list -> _rules.value = list }
        }
    }

    fun setSource(source: ThreatSource) {
        _selectedSource.value = source
    }

    fun addRule(ruleId: String) {
        viewModelScope.launch {
            ruleRepository.addBlockedRule(_selectedSource.value, ruleId)
        }
    }

    fun removeRule(ruleId: String) {
        viewModelScope.launch {
            ruleRepository.removeBlockedRule(_selectedSource.value, ruleId)
        }
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(RulesViewModel::class.java)) {
                        return RulesViewModel(application) as T
                    }
                    error("Unknown ViewModel: ${modelClass.name}")
                }
            }
        }
    }
}
