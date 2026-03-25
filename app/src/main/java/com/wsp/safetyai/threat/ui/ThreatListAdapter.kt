package com.wsp.safetyai.threat.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.wsp.safetyai.R
import com.wsp.safetyai.databinding.ItemThreatRowBinding
import com.wsp.safetyai.threat.model.ThreatSource
import com.wsp.safetyai.threat.model.ThreatStatus

class ThreatListAdapter(
    private val onItemClick: (Long) -> Unit
) : RecyclerView.Adapter<ThreatListAdapter.ViewHolder>() {

    private val items = mutableListOf<ThreatListRow>()

    fun submit(list: List<ThreatListRow>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemThreatRowBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(
        private val binding: ItemThreatRowBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(row: ThreatListRow) {
            val context = binding.root.context
            binding.titleText.text = context.getString(
                R.string.threat_row_title,
                row.source.toLabel(context),
                row.riskLevel.name,
                row.score
            )
            binding.subtitleText.text = row.descriptionPreview
            binding.metaText.text = context.getString(
                R.string.threat_row_meta,
                row.status.toLabel(context)
            )
            binding.root.setOnClickListener { onItemClick(row.id) }
        }
    }
}

private fun ThreatSource.toLabel(context: android.content.Context): String {
    val resId = when (this) {
        ThreatSource.MODEL_OUTPUT -> R.string.source_model_output
        ThreatSource.TOOL_CHAIN -> R.string.source_tool_chain
        ThreatSource.DATA_PIPELINE -> R.string.source_data_pipeline
        ThreatSource.EXTERNAL_INTEGRATION -> R.string.source_external_integration
    }
    return context.getString(resId)
}

private fun ThreatStatus.toLabel(context: android.content.Context): String {
    val resId = when (this) {
        ThreatStatus.OPEN -> R.string.status_open
        ThreatStatus.TRIAGED -> R.string.status_triaged
        ThreatStatus.MITIGATED -> R.string.status_mitigated
        ThreatStatus.CLOSED -> R.string.status_closed
    }
    return context.getString(resId)
}
