package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.ReportDetailModel
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ReportdetailcustomBinding



class ReportsDetailAdapter(private val topiclist: List<ReportDetailModel>) : RecyclerView.Adapter<ReportsDetailAdapter.ViewHolder>() {

    // A mutable list to keep track of updated data
    private val updatedList = topiclist.toMutableList()
    private val changedItems = mutableSetOf<Int>()

    inner class ViewHolder(val binding: ReportdetailcustomBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(topic: ReportDetailModel, position: Int) {
            binding.subtopic.text = topic.topic

            // Set the radio button checked state based on the current level
            when (topic.level) {
                "Beginner" -> binding.beginner.isChecked = true
                "Intermediate" -> binding.intermediate.isChecked = true
                "Advanced" -> binding.advanced.isChecked = true
            }

            binding.beginner.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked && updatedList[position].level != "Beginner") {
                    updatedList[position].level = "Beginner"
                    changedItems.add(position)  // Track changes
                }
            }
            binding.intermediate.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked && updatedList[position].level != "Intermediate") {
                    updatedList[position].level = "Intermediate"
                    changedItems.add(position)  // Track changes
                }
            }

            binding.advanced.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked && updatedList[position].level != "Advanced") {
                    updatedList[position].level = "Advanced"
                    changedItems.add(position)  // Track changes
                }
            }
        }
    }

    // Method to retrieve the updated list
    fun getChangedItems(): List<ReportDetailModel> {
        return changedItems.map { updatedList[it] }  // Get only changed items by their positions
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ReportdetailcustomBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = topiclist.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val topic = topiclist[position]
        holder.bind(topic, position)
    }
}
