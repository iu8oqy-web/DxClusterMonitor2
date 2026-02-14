package com.nec.dxcluster.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nec.dxcluster.data.model.DXSpot
import com.nec.dxcluster.databinding.ItemSpotBinding
import java.util.concurrent.TimeUnit

class SpotAdapter(
    private val onItemClick: (DXSpot) -> Unit
) : ListAdapter<DXSpot, SpotAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSpotBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemSpotBinding) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(spot: DXSpot) {
            binding.apply {
                textFrequency.text = String.format("%.1f", spot.frequency)
                textBand.text = spot.band
                textMode.text = spot.mode
                textDxFlag.text = spot.dxFlag
                textDxCall.text = spot.dxCall
                textDxCountry.text = spot.dxCountry
                textSpotterFlag.text = spot.spotterFlag
                textSpotterCall.text = spot.spotter
                textComment.text = spot.comment.ifEmpty { "-" }
                textCluster.text = spot.cluster
                textTime.text = getTimeAgo(spot.timestamp.time)

                root.setOnClickListener { onItemClick(spot) }
            }
        }

        private fun getTimeAgo(timestamp: Long): String {
            val diff = System.currentTimeMillis() - timestamp
            val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
            val hours = TimeUnit.MILLISECONDS.toHours(diff)
            return when {
                minutes < 1 -> "now"
                minutes < 60 -> "${minutes}m"
                else -> "${hours}h"
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<DXSpot>() {
        override fun areItemsTheSame(oldItem: DXSpot, newItem: DXSpot) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: DXSpot, newItem: DXSpot) = oldItem == newItem
    }
}
