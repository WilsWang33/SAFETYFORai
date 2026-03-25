package com.wsp.safetyai

import android.app.Application
import com.wsp.safetyai.data.local.AppDatabase
import com.wsp.safetyai.threat.repo.ThreatRepository
import com.wsp.safetyai.threat.repo.ThreatRuleRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SafetyAiApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database by lazy { AppDatabase.getInstance(this) }

    val threatRepository by lazy {
        ThreatRepository(database.threatDao(), database.timelineDao())
    }

    val ruleRepository by lazy {
        ThreatRuleRepository(database.blockedRuleDao())
    }

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            AppBootstrap.seedIfEmpty(database)
        }
    }
}
