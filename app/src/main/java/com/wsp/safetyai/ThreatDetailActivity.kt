package com.wsp.safetyai

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.wsp.safetyai.databinding.ActivityThreatDetailBinding
import com.wsp.safetyai.threat.model.ThreatStatus
import com.wsp.safetyai.threat.ui.ThreatDetailUi
import com.wsp.safetyai.threat.ui.ThreatDetailViewModel
import com.wsp.safetyai.threat.ui.TimelineAdapter
import kotlinx.coroutines.launch

class ThreatDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityThreatDetailBinding
    private val timelineAdapter = TimelineAdapter()

    private val threatId: Long by lazy {
        intent.getLongExtra(EXTRA_THREAT_ID, -1L)
    }

    private val viewModel: ThreatDetailViewModel by viewModels {
        ThreatDetailViewModel.factory(application, threatId)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityThreatDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (threatId < 0L) {
            Toast.makeText(this, R.string.detail_invalid_id, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = getString(R.string.detail_screen_title)

        val statusLabels = ThreatStatus.entries.map { getString(it.labelRes()) }
        binding.statusSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            statusLabels
        )

        binding.timelineRecycler.layoutManager = LinearLayoutManager(this)
        binding.timelineRecycler.adapter = timelineAdapter

        binding.applyStatusButton.setOnClickListener {
            val newStatus = ThreatStatus.entries[binding.statusSpinner.selectedItemPosition]
            val label = getString(newStatus.labelRes())
            viewModel.applyStatus(
                newStatus,
                getString(R.string.timeline_status_changed, label)
            )
        }

        binding.addNoteButton.setOnClickListener {
            val text = binding.noteInput.text?.toString().orEmpty()
            viewModel.addNote(text)
            binding.noteInput.text?.clear()
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.detail.collect { ui ->
                        if (ui == null) return@collect
                        bindDetail(ui)
                    }
                }
                launch {
                    viewModel.timeline.collect { events ->
                        timelineAdapter.submit(events)
                    }
                }
            }
        }
    }

    private fun bindDetail(ui: ThreatDetailUi) {
        binding.detailTitle.text = getString(R.string.detail_header, ui.id)
        val report = ui.report
        binding.detailSource.text = getString(
            R.string.detail_source,
            getString(report.source.labelRes())
        )
        binding.detailSeverity.text = getString(R.string.detail_severity, report.severity)
        binding.detailConfidence.text = getString(
            R.string.detail_confidence,
            (report.confidence * 100).toInt()
        )
        binding.detailAffected.text = getString(R.string.detail_affected, report.affectedUsers)
        binding.detailContainment.text = if (report.containmentReady) {
            getString(R.string.detail_containment_ready)
        } else {
            getString(R.string.detail_containment_missing)
        }
        binding.detailDescription.text = report.description
        binding.detailRisk.text = getString(
            R.string.risk_level,
            ui.evaluation.level.name,
            ui.evaluation.score
        )
        binding.detailReason.text = getString(R.string.risk_reason, ui.evaluation.reason)

        val idx = ThreatStatus.entries.indexOf(ui.status).coerceAtLeast(0)
        binding.statusSpinner.setSelection(idx)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    companion object {
        const val EXTRA_THREAT_ID = "extra_threat_id"

        fun intent(context: Context, threatId: Long): Intent {
            return Intent(context, ThreatDetailActivity::class.java).putExtra(
                EXTRA_THREAT_ID,
                threatId
            )
        }
    }
}

private fun com.wsp.safetyai.threat.model.ThreatSource.labelRes(): Int = when (this) {
    com.wsp.safetyai.threat.model.ThreatSource.MODEL_OUTPUT -> R.string.source_model_output
    com.wsp.safetyai.threat.model.ThreatSource.TOOL_CHAIN -> R.string.source_tool_chain
    com.wsp.safetyai.threat.model.ThreatSource.DATA_PIPELINE -> R.string.source_data_pipeline
    com.wsp.safetyai.threat.model.ThreatSource.EXTERNAL_INTEGRATION ->
        R.string.source_external_integration
}

private fun ThreatStatus.labelRes(): Int = when (this) {
    ThreatStatus.OPEN -> R.string.status_open
    ThreatStatus.TRIAGED -> R.string.status_triaged
    ThreatStatus.MITIGATED -> R.string.status_mitigated
    ThreatStatus.CLOSED -> R.string.status_closed
}
