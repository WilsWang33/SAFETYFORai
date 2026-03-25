package com.wsp.safetyai

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.wsp.safetyai.databinding.ActivityMainBinding
import com.wsp.safetyai.threat.ui.ThreatListAdapter
import com.wsp.safetyai.threat.ui.ThreatListViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: ThreatListViewModel by viewModels {
        ThreatListViewModel.factory(application)
    }

    private val listAdapter = ThreatListAdapter { threatId ->
        startActivity(ThreatDetailActivity.intent(this, threatId))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        title = getString(R.string.home_title)
        binding.threatRecycler.layoutManager = LinearLayoutManager(this)
        binding.threatRecycler.adapter = listAdapter

        binding.addSampleFab.setOnClickListener {
            viewModel.addSampleThreat()
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.items.collect { rows ->
                    listAdapter.submit(rows)
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_rules -> {
                startActivity(Intent(this, RulesActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
