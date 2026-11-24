package com.example.estatepass.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.estatepass.database.VisitorLog
import com.example.estatepass.databinding.ItemVisitorBinding

// Lecture 2 (Higher-order lambda parameter) + Lecture 5 (RecyclerView.Adapter & ViewHolder)
class VisitorAdapter(
    private var visitorList: List<VisitorLog>,
    private val onItemClicked: (VisitorLog) -> Unit
) : RecyclerView.Adapter<VisitorAdapter.VisitorViewHolder>() {

    class VisitorViewHolder(val binding: ItemVisitorBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VisitorViewHolder {
        val binding = ItemVisitorBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VisitorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VisitorViewHolder, position: Int) {
        val current = visitorList[position]
        holder.binding.tvVisitorName.text = current.visitorName
        holder.binding.tvHouseBadge.text = "House ${current.hostHouseNumber}"

        // Lecture 1: String interpolation ($) and Elvis operator (?:)
        val statusText = current.timeOut ?: "Still Inside"
        holder.binding.tvDetails.text = "${current.visitorType} • ${current.idOrPlate} • In: ${current.timeIn} ($statusText)"

        holder.itemView.setOnClickListener {
            onItemClicked(current)
        }
    }

    override fun getItemCount(): Int = visitorList.size

    fun updateData(newList: List<VisitorLog>) {
        visitorList = newList
        notifyDataSetChanged()
    }
}