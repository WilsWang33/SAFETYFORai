package com.wsp.safetyai.threat.repo

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wsp.safetyai.data.local.AppDatabase
import com.wsp.safetyai.threat.model.ThreatSource
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ThreatRuleRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: ThreatRuleRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        repository = ThreatRuleRepository(database.blockedRuleDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun addBlockedRule_shouldBeQueryable() = runBlocking {
        val ruleId = "unsafe_auto_exec"
        repository.addBlockedRule(ThreatSource.TOOL_CHAIN, ruleId)
        assertTrue(repository.isRuleBlocked(ThreatSource.TOOL_CHAIN, ruleId))
    }

    @Test
    fun emptyRule_shouldBeIgnored() = runBlocking {
        repository.addBlockedRule(ThreatSource.DATA_PIPELINE, " ")
        assertFalse(repository.isRuleBlocked(ThreatSource.DATA_PIPELINE, ""))
    }
}
