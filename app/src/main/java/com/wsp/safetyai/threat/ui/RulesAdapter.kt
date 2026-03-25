package com.wsp.safetyai.threat.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.wsp.safetyai.databinding.ItemRuleRowBinding

class RulesAdapter(
    private val onDelete: (String) -> Unit
) : RecyclerView.Adapter<RulesAdapter.ViewHolder>() {

    private val items = mutableListOf<String>()

    fun submit(list: List<String>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRuleRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(
        private val binding: ItemRuleRowBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(ruleId: String) {
            binding.ruleIdText.text = ruleId
            binding.deleteRuleButton.setOnClickListener { onDelete(ruleId) }
        }
    }
}
