package com.wsp.safetyai.threat.ui

import android.text.format.DateFormat
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.wsp.safetyai.databinding.ItemTimelineRowBinding
import com.wsp.safetyai.data.local.ThreatTimelineEntity

class TimelineAdapter : RecyclerView.Adapter<TimelineAdapter.ViewHolder>() {

    private val items = mutableListOf<ThreatTimelineEntity>()

    fun submit(list: List<ThreatTimelineEntity>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTimelineRowBinding.inflate(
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

    class ViewHolder(
        private val binding: ItemTimelineRowBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(entity: ThreatTimelineEntity) {
            val context = binding.root.context
            binding.timeText.text = DateUtils.formatDateTime(
                context,
                entity.createdAt,
                DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME
            )
            binding.messageText.text = entity.message
        }
    }
}
