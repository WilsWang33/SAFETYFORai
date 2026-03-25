package com.wsp.safetyai

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.wsp.safetyai.databinding.ActivityRulesBinding
import com.wsp.safetyai.threat.model.ThreatSource
import com.wsp.safetyai.threat.ui.RulesAdapter
import com.wsp.safetyai.threat.ui.RulesViewModel
import kotlinx.coroutines.launch

class RulesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRulesBinding

    private val viewModel: RulesViewModel by viewModels {
        RulesViewModel.factory(application)
    }

    private val rulesAdapter = RulesAdapter { ruleId ->
        viewModel.removeRule(ruleId)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRulesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = getString(R.string.rules_title)

        val sources = ThreatSource.entries.toList()
        val labels = sources.map { getString(it.labelRes()) }
        binding.sourceSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            labels
        )

        binding.sourceSpinner.setSelection(sources.indexOf(ThreatSource.MODEL_OUTPUT).coerceAtLeast(0))

        binding.sourceSpinner.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?,
                    view: android.view.View?,
                    position: Int,
                    id: Long
                ) {
                    viewModel.setSource(sources[position])
                }

                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
            }

        binding.rulesRecycler.layoutManager = LinearLayoutManager(this)
        binding.rulesRecycler.adapter = rulesAdapter

        binding.addRuleFab.setOnClickListener {
            showAddRuleDialog()
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.rules.collect { list ->
                    rulesAdapter.submit(list)
                }
            }
        }
    }

    private fun showAddRuleDialog() {
        val padding = (16 * resources.displayMetrics.density).toInt()
        val layout = TextInputLayout(this).apply {
            setPadding(padding, padding, padding, 0)
            hint = getString(R.string.rules_add_hint)
        }
        val input = TextInputEditText(layout.context).apply {
            layout.addView(this)
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.rules_add_title)
            .setView(layout)
            .setPositiveButton(R.string.rules_add_positive) { _, _ ->
                viewModel.addRule(input.text?.toString().orEmpty())
            }
            .setNegativeButton(R.string.rules_add_negative, null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}

private fun ThreatSource.labelRes(): Int = when (this) {
    ThreatSource.MODEL_OUTPUT -> R.string.source_model_output
    ThreatSource.TOOL_CHAIN -> R.string.source_tool_chain
    ThreatSource.DATA_PIPELINE -> R.string.source_data_pipeline
    ThreatSource.EXTERNAL_INTEGRATION -> R.string.source_external_integration
}
