package com.VKANVSolutionsPrivatedLimited.FefdyTeachers

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.Model.NumberofDetails
import com.VKANVSolutionsPrivatedLimited.FefdyTeachers.databinding.ItemNumberofdetailsBinding

class NumberOfDetailsAdapter(private val list: List<NumberofDetails>) : RecyclerView.Adapter<NumberOfDetailsAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemNumberofdetailsBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: NumberofDetails) {
            binding.points.text = item.points.toString()?:""
            binding.stars.text = item.stars.toString()?:""
            binding.responsetime.text = item.responsetime?:""
            binding.date.text = item.date?:""
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNumberofdetailsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int {
        return list.size
    }
}
